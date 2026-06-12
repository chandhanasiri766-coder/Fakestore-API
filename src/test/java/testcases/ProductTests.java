package testcases;

import pojo.Product;
import routes.Routes;
import utils.ConfigReader;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import payloads.Payload;

import org.testng.ITestContext;
import org.testng.annotations.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;

public class ProductTests extends BaseClass {
	
	@Test(description = "Test to retrive all the prodcuts")
	public void testGetAllProducts() {
		given()
		.when()
		    .get(Routes.GET_ALL_PRODUCTS)
		.then()
		    .statusCode(200)
		    .body("size()", greaterThan(0))
		    .log().body();
	}
	
	@Test(description = "Test to retrive a single product by ID")
	public void testGetProductbyId() {
		int productId = configReader.getIntProperty("productId");
		given()
		    .pathParam("id", productId)
		.when()
		    .get(Routes.GET_PRODUCT_BY_ID)
		.then()
		    .statusCode(200)
		    .log().body();
	}
	
	@Test(description = "Test to retrive a limited number of products")
	public void testGetLimitedProducts() {
		given()
		   .pathParam("limit",3)
	    .when()
		   .get(Routes.GET_PRODUCTS_WITH_LIMIT)
	    .then()
		   .statusCode(200)
		   .log().body()
		   .body("size()",equalTo(3));
	}

	@Test(description = "Test to retreive products sorted in descending order")
	public void testGetSortedProducts() {
		Response response = 
	        given()
			    .pathParam("order", "desc")
			.when()
			    .get(Routes.GET_PRODUCTS_SORTED)
			.then()
				.statusCode(200)
				.extract().response();

		List<Integer> productIds = response.jsonPath().getList("id", Integer.class);
		assertThat(isSortedDescending(productIds), is(true));
	}
	
	
	
	@Test(description = "Test to retreive products sorted in Ascending order")
	public void testGetSortedProductsAsc() {
		Response response = 
		   given()
		       .pathParam("order", "asc")
		   .when()
		       .get(Routes.GET_PRODUCTS_SORTED)
		   .then()
				.statusCode(200)
				.extract().response();

		List<Integer> productIds = response.jsonPath().getList("id", Integer.class);
		assertThat(isSortedAscending(productIds), is(true));
	}
	
	@Test(description = "Test to get all product categories")
	public void testGetAllCategories() {
		given()
		.when()
		    .get(Routes.GET_ALL_CATEGORIES)
		.then()
		    .statusCode(200)
		    .body("size()", greaterThan(0))
		    .log().body();
	}
	
	@Test(description = "Test products by category")
	public void testGetProducstByCategory() {
		given()
		    .pathParam("category", "electronics")
		.when()
		    .get(Routes.GET_PRODUCTS_BY_CATEGORY)
		.then()
		    .statusCode(200)
		    .body("size()", greaterThan(0))
		    .body("size()",greaterThan(0))
			.body("category", everyItem(notNullValue()))
			.body("category", everyItem(equalTo("electronics")))
			.log().body();
	}
	
	@Test(description = "Test to add a new product")
	public void testAddNewProduct() {
		Product newProduct = Payload.productPayload();

		int productId = 
	         given()
	             .contentType(ContentType.JSON)
	             .body(newProduct)
	         .when()
	              .post(Routes.CREATE_PRODUCT)
	         .then()
	               .log().body()
	               .statusCode(201)
	               .body("id", notNullValue())
	               .body("title", equalTo(newProduct.getTitle()))
	               .extract().jsonPath().getInt("id"); 																	
		System.out.println(productId);
	}
	
	@Test(description = "Test to update an existing product")
	public void testUpdateProduct() {
		int productId = configReader.getIntProperty("productId");

		Product updatedPayload = Payload.productPayload();

		given()
		     .contentType(ContentType.JSON)
		     .body(updatedPayload)
		     .pathParam("id", productId)
	    .when()
	          .put(Routes.UPDATE_PRODUCT)
	    .then()
	          .log().body()
	          .statusCode(200)
			  .body("title", equalTo(updatedPayload.getTitle()));
	}

	@Test(description = "Test to delete a product")
	public void testDeleteProduct() {
		int productId = configReader.getIntProperty("productId");

		given()
		    .pathParam("id", productId)
		.when()
		     .delete(Routes.DELETE_PRODUCT)
		.then()
		     .statusCode(200);
	}
		
}
