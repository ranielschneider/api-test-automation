package modulos.produto;

import dataFactory.ProdutoDataFactory;
import dataFactory.UsuarioDataFactory;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.equalTo;

@DisplayName("Testes de API REST do módulo de produto")
public class ProdutoTest {

    private String token;

    @BeforeEach
    public void beforeEach() {

        // Configuração da API
        baseURI = "http://165.227.93.41";
        basePath = "/lojinha";

        // Autenticação do usuário administrador
        this.token = given()
                .contentType(ContentType.JSON)
                .body(UsuarioDataFactory.criarUsuarioAdministrador())
                .when()
                .post("/v2/login")
                .then()
                .extract()
                .path("data.token");
    }

    @Test
    @DisplayName("Não permitir cadastrar produto com valor igual a zero")
    public void testValidarLimiteMinimoValorProduto() {

        given()
                .contentType(ContentType.JSON)
                .header("token", this.token)
                .body(ProdutoDataFactory.criarProdutoComumComOValorIgualA(0.00))
                .when()
                .post("/v2/produtos")
                .then()
                .assertThat()
                .body("error", equalTo(
                        "O valor do produto deve estar entre R$ 0,01 e R$ 7.000,00"
                ))
                .statusCode(422);
    }

    @Test
    @DisplayName("Não permitir cadastrar produto com valor superior a R$ 7.000,00")
    public void testValidarLimiteMaximoValorProduto() {

        given()
                .contentType(ContentType.JSON)
                .header("token", this.token)
                .body(ProdutoDataFactory.criarProdutoComumComOValorIgualA(7000.01))
                .when()
                .post("/v2/produtos")
                .then()
                .assertThat()
                .body("error", equalTo(
                        "O valor do produto deve estar entre R$ 0,01 e R$ 7.000,00"
                ))
                .statusCode(422);
    }
}
