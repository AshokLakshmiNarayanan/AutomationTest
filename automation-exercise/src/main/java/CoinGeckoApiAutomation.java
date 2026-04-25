import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class CoinGeckoApiAutomation {

    public static void main(String[] args) {
        try {
            Response response = given()
                    .baseUri("https://api.coingecko.com/api/v3")
                    .when()
                    .get("/coins/bitcoin")
                    .then()
                    .statusCode(200)
                    .extract()
                    .response();

            JsonPath json = response.jsonPath();

            Map<String, Object> currentPrice = json.getMap("market_data.current_price");
            if (currentPrice == null) {
                throw new RuntimeException("market_data.current_price is missing");
            }

            boolean hasUsd = currentPrice.containsKey("usd");
            boolean hasGbp = currentPrice.containsKey("gbp");
            boolean hasEur = currentPrice.containsKey("eur");

            if (hasUsd && hasGbp && hasEur) {
                System.out.println("PASS: USD, GBP, EUR are present");
            } else {
                throw new RuntimeException("FAIL: USD/GBP/EUR not found in current price");
            }

            Map<String, Object> marketCap = json.getMap("market_data.market_cap");
            Map<String, Object> totalVolume = json.getMap("market_data.total_volume");

            if (marketCap == null || totalVolume == null) {
                throw new RuntimeException("FAIL: market_cap or total_volume is missing");
            }

            if (marketCap.containsKey("usd") && marketCap.containsKey("gbp") && marketCap.containsKey("eur")) {
                System.out.println("PASS: market_cap exists for USD, GBP, EUR");
            } else {
                throw new RuntimeException("FAIL: market_cap missing for one or more currencies");
            }

            if (totalVolume.containsKey("usd") && totalVolume.containsKey("gbp") && totalVolume.containsKey("eur")) {
                System.out.println("PASS: total_volume exists for USD, GBP, EUR");
            } else {
                throw new RuntimeException("FAIL: total_volume missing for one or more currencies");
            }

            Float priceChange24h = json.getFloat("market_data.price_change_percentage_24h");
            if (priceChange24h != null) {
                System.out.println("PASS: price_change_percentage_24h = " + priceChange24h);
            } else {
                throw new RuntimeException("FAIL: price_change_percentage_24h is missing");
            }

            List<String> homepages = json.getList("links.homepage");
            boolean hasNonEmptyHomepage = false;

            if (homepages != null) {
                for (String homepage : homepages) {
                    if (homepage != null && !homepage.trim().isEmpty()) {
                        hasNonEmptyHomepage = true;
                        System.out.println("PASS: Homepage URL = " + homepage);
                        break;
                    }
                }
            }

            if (!hasNonEmptyHomepage) {
                throw new RuntimeException("FAIL: Homepage URL is empty");
            }

            System.out.println("ALL API VALIDATIONS PASSED");

        } catch (Exception e) {
            System.out.println("TEST FAILED: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
