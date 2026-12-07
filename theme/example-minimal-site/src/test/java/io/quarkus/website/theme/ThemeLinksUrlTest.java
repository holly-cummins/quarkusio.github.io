package io.quarkus.website.theme;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;

import java.util.Map;

import org.junit.jupiter.api.Test;

import io.quarkiverse.roq.testing.RoqAndRoll;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.QuarkusTestProfile;
import io.quarkus.test.junit.TestProfile;
import io.restassured.RestAssured;

/** The theme's relative footer links follow quarkus-website-theme.links-url, like the header menus. */
@QuarkusTest
@RoqAndRoll(port = 8085)
@TestProfile(ThemeLinksUrlTest.LinksUrlProfile.class)
class ThemeLinksUrlTest {

    public static class LinksUrlProfile implements QuarkusTestProfile {
        @Override
        public Map<String, String> getConfigOverrides() {
            return Map.of("quarkus-website-theme.links-url", "https://example.org/docs/");
        }
    }

    @Test
    void footerLinksAreResolvedAgainstLinksUrl() {
        RestAssured.get("/").then().statusCode(200)
                .body(containsString("<a href=\"https://example.org/docs/about\" target=\"_blank\">About</a>"))
                .body(containsString("<a href=\"https://example.org/docs/\" target=\"_blank\">Home</a>"))
                .body(not(containsString("<a href=\"https://quarkus.io/about\" target=\"_blank\">")))
                // absolute links are left alone
                .body(containsString("<a href=\"https://x.com/quarkusio\" target=\"_blank\">X</a>"));
    }
}
