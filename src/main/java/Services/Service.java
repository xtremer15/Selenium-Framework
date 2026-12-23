package Services;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import lombok.Getter;

import java.util.Map;

@Getter
public class Service {

    private final String name = "tito";
    private final String pass = "ceva";

    public ValidatableResponse httpGET(Map<String, ?> queryParams) {
        return RestAssured.given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .queryParams(queryParams)
                .when()
                .get()
                .then()
                .log().all()
                .statusCode(200);
    }
}
