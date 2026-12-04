#!/usr/bin/env python3
"""Fetches Morocco's national average gasoline (Octane-95) price and writes fuel-price.json.

Run daily by .github/workflows/fuel-price.yml, which publishes the file on the `data` branch
(a commit only when the price changes). The app and the website download that one file when
the owner taps "Today's price", so pages are parsed in exactly one place, and the reader's
request goes to GitHub, never to a price site.

Sources, in order:
1. GlobalPetrolPrices.com (CC BY-NC-ND 3.0, attribution kept in the JSON): one national
   weekly average, quoted in dirhams. It sometimes revises a week's figure after publishing,
   which is why this runs daily rather than once a week.
2. DailyFuels.com, only if (1) fails. Its fuel data is GlobalPetrolPrices' USD price
   (2 decimals) times a live USD→MAD rate, so it moves with the exchange rate while Moroccan
   pumps, which price in dirhams, do not. Good enough to keep the button working when (1)
   changes its layout; the workflow warns so the primary parser gets fixed.

A station's real price can differ by brand and city.

    python3 scripts/fuel/fetch_price.py [out.json]
"""
import datetime
import json
import pathlib
import re
import sys
import urllib.request

GPP_URL = "https://www.globalpetrolprices.com/Morocco/gasoline_prices/"
DAILYFUELS_URL = "https://dailyfuels.com/morocco/"
USER_AGENT = "scooter-companion-fuel-bot (daily; github.com/achma-learning/scooter-companion)"

# "The current gasoline price in  Morocco is  MAD 15.18 per liter or USD 1.52 per liter and
# was updated on 05-Oct-2026."  Group 1 = MAD price, group 2 = date as dd-Mon-yyyy.
GPP_SENTENCE = re.compile(
    r"current gasoline price in\s+Morocco is\s+MAD\s+(\d+(?:\.\d+)?)\s+per liter.*?updated on\s+(\d{2}-[A-Z][a-z]{2}-\d{4})",
    re.S,
)

# DailyFuels renders "د.م." (the dirham sign) before local prices.
_DH = r"د\.م\.\s*"
# The gasoline row of the price table: <td class="td-local" id="loc-petrol">د.م. 14.45</td>
DF_CELL = re.compile(r'id="loc-petrol"[^>]*>\s*' + _DH + r"(\d+(?:\.\d+)?)\s*<")
# The same figure in the page summary: "Gasoline in Morocco: د.م. 14.45/L."
DF_SUMMARY = re.compile(r"Gasoline in Morocco:\s*" + _DH + r"(\d+(?:\.\d+)?)\s*/L")
# The local column must be dirhams, or the cell holds another currency.
DF_LOCAL_HEADER = re.compile(r'id="th-local"[^>]*>\s*MAD\s*/')
DF_DATE = re.compile(r'"dateModified"\s*:\s*"(\d{4}-\d{2}-\d{2})"|id="updated-date"[^>]*>\s*(\d{4}-\d{2}-\d{2})')

# Pump prices outside this band (MAD/L) mean the page changed, not the market.
MIN_PRICE, MAX_PRICE = 5.0, 40.0


def _record(price: float, as_of: str, source: str, url: str, note: str) -> dict:
    if not MIN_PRICE <= price <= MAX_PRICE:
        raise ValueError(f"implausible price {price} MAD/L")
    return {
        "format": "agility-fuel-price",
        "version": 1,
        "country": "MA",
        "fuel": "gasoline-95",
        "currency": "MAD",
        "pricePerLiter": price,
        "asOf": as_of,
        "source": source,
        "sourceUrl": url,
        # Both sources' fuel figures are GlobalPetrolPrices data under this licence.
        "license": "CC BY-NC-ND 3.0",
        "note": note,
    }


def parse_gpp(html: str) -> dict:
    m = GPP_SENTENCE.search(html)
    if not m:
        raise ValueError("GlobalPetrolPrices: price sentence not found; the page layout probably changed")
    as_of = datetime.datetime.strptime(m.group(2), "%d-%b-%Y").date().isoformat()
    return _record(
        float(m.group(1)), as_of, "GlobalPetrolPrices.com", GPP_URL,
        "National weekly average; your station's price may differ.",
    )


def parse_dailyfuels(html: str) -> dict:
    cell = DF_CELL.search(html)
    m = cell or DF_SUMMARY.search(html)
    if not m:
        raise ValueError("DailyFuels: gasoline price not found; the page layout probably changed")
    if cell and not DF_LOCAL_HEADER.search(html):
        raise ValueError("DailyFuels: the local price column is not in MAD")
    d = DF_DATE.search(html)
    if not d:
        raise ValueError("DailyFuels: update date not found; the page layout probably changed")
    return _record(
        float(m.group(1)), d.group(1) or d.group(2),
        "DailyFuels.com (GlobalPetrolPrices.com data)", DAILYFUELS_URL,
        "National weekly average converted from USD at the day's exchange rate; "
        "your station's price may differ.",
    )


def fetch(url: str) -> str:
    req = urllib.request.Request(url, headers={"User-Agent": USER_AGENT})
    with urllib.request.urlopen(req, timeout=30) as res:
        return res.read().decode("utf-8", "replace")


def read_price(get=fetch) -> dict:
    """The primary source, or the fallback with a GitHub Actions warning. Raises if both fail."""
    try:
        return parse_gpp(get(GPP_URL))
    except Exception as primary:  # network error or layout change: try the fallback
        print(f"::warning::GlobalPetrolPrices failed ({primary}); using DailyFuels", file=sys.stderr)
        try:
            return parse_dailyfuels(get(DAILYFUELS_URL))
        except Exception as fallback:
            raise RuntimeError(f"both sources failed: {primary} | {fallback}") from fallback


def main() -> None:
    out = pathlib.Path(sys.argv[1] if len(sys.argv) > 1 else "fuel-price.json")
    data = read_price()
    out.write_text(json.dumps(data, indent=1) + "\n", encoding="utf-8")
    print(f"wrote {out}: {data['pricePerLiter']} MAD/L as of {data['asOf']} ({data['source']})")


if __name__ == "__main__":
    main()
