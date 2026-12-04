import unittest

from fetch_price import DAILYFUELS_URL, GPP_URL, parse_dailyfuels, parse_gpp, read_price

GPP_PAGE = """<title>Morocco gasoline prices, 05-Oct-2026 | GlobalPetrolPrices.com</title>
<div>The current gasoline price in  Morocco is  MAD 15.18 per liter or USD 1.52 per liter and
was updated on 05-Oct-2026. </div>"""

# Fragments of https://dailyfuels.com/morocco/ as served on 2026-12-04.
DF_PAGE = """<title>Morocco Fuel Prices Today — Gasoline د.م. 14.45/L, Diesel د.م. 15.66/L (December 2026)</title>
<meta name="description" content="Gasoline in Morocco: د.م. 14.45/L. Diesel: د.م. 15.66/L. Updated December 2026. Compare with 27+ countries in Africa. No signup, free.">
<script type="application/ld+json">{"@type": "Dataset",
    "dateModified": "2026-12-04",
    "variableMeasured": [{"name": "Gasoline Price", "value": 1.43, "unitText": "USD/liter"}]}</script>
<span class="live-badge"><span class="live-dot"></span> Exchange rates live</span>
    &nbsp;·&nbsp; Updated: <span id="updated-date">2026-12-04</span>
<table><thead><tr><th>Fuel Type</th><th>USD / Liter</th><th id="th-local">MAD / Liter</th><th>vs World Avg</th></tr></thead>
<tbody><tr><td class="td-fuel">&#9981; Gasoline (Petrol)</td><td class="td-usd">$1.430</td>
<td class="td-local" id="loc-petrol">د.م. 14.45</td><td><span class='vw-dn'>-1.6%</span></td></tr>
<tr><td class="td-fuel">🚛 Diesel</td><td class="td-usd">$1.550</td><td class="td-local" id="loc-diesel">د.م. 15.66</td></tr></tbody></table>"""


class GlobalPetrolPricesTest(unittest.TestCase):
    def test_reads_price_and_date(self):
        d = parse_gpp(GPP_PAGE)
        self.assertEqual(d["pricePerLiter"], 15.18)
        self.assertEqual(d["asOf"], "2026-10-05")
        self.assertEqual(d["currency"], "MAD")
        self.assertEqual(d["source"], "GlobalPetrolPrices.com")

    def test_layout_change_fails_loudly(self):
        with self.assertRaises(ValueError):
            parse_gpp("<html>maintenance</html>")

    def test_rejects_implausible_price(self):
        with self.assertRaises(ValueError):
            parse_gpp(GPP_PAGE.replace("15.18", "1518"))


class DailyFuelsTest(unittest.TestCase):
    def test_reads_gasoline_not_diesel(self):
        d = parse_dailyfuels(DF_PAGE)
        self.assertEqual(d["pricePerLiter"], 14.45)
        self.assertEqual(d["asOf"], "2026-12-04")
        self.assertEqual(d["format"], "agility-fuel-price")
        self.assertEqual(d["sourceUrl"], DAILYFUELS_URL)
        self.assertIn("GlobalPetrolPrices", d["source"])

    def test_summary_sentence_when_table_is_gone(self):
        page = DF_PAGE.replace('id="loc-petrol"', 'id="petrol-x"')
        self.assertEqual(parse_dailyfuels(page)["pricePerLiter"], 14.45)

    def test_date_from_header_when_json_ld_is_gone(self):
        page = DF_PAGE.replace('"dateModified": "2026-12-04",', "")
        self.assertEqual(parse_dailyfuels(page)["asOf"], "2026-12-04")

    def test_refuses_a_column_in_another_currency(self):
        with self.assertRaises(ValueError):
            parse_dailyfuels(DF_PAGE.replace("MAD / Liter", "EUR / Liter"))

    def test_layout_change_fails_loudly(self):
        with self.assertRaises(ValueError):
            parse_dailyfuels("<html>maintenance</html>")

    def test_rejects_implausible_price(self):
        with self.assertRaises(ValueError):
            parse_dailyfuels(DF_PAGE.replace("د.م. 14.45<", "د.م. 1445<"))


class ReadPriceTest(unittest.TestCase):
    def test_prefers_global_petrol_prices(self):
        pages = {GPP_URL: GPP_PAGE, DAILYFUELS_URL: DF_PAGE}
        self.assertEqual(read_price(pages.__getitem__)["pricePerLiter"], 15.18)

    def test_falls_back_to_daily_fuels(self):
        pages = {GPP_URL: "<html>new layout</html>", DAILYFUELS_URL: DF_PAGE}
        self.assertEqual(read_price(pages.__getitem__)["pricePerLiter"], 14.45)

    def test_falls_back_on_network_error(self):
        def get(url):
            if url == GPP_URL:
                raise OSError("HTTP 403")
            return DF_PAGE
        self.assertEqual(read_price(get)["pricePerLiter"], 14.45)

    def test_both_failing_is_an_error(self):
        with self.assertRaises(RuntimeError):
            read_price(lambda url: "<html>down</html>")


if __name__ == "__main__":
    unittest.main()
