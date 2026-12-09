package com.example.cafeordersystem.controller;

import java.util.List;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.cafeordersystem.entity.Product;
import com.example.cafeordersystem.model.Cart;
import com.example.cafeordersystem.service.CartService;
import com.example.cafeordersystem.service.ProductService;
import com.example.cafeordersystem.type.ProductCategory;

@Controller
public class ProductController {

	private final ProductService productService;
	private final CartService cartService;

	public ProductController(ProductService productService, CartService cartService) {
		this.productService = productService;
		this.cartService = cartService;
	}

	/* =====================================
	   管理者専用商品一覧
	===================================== */
	//URL指定
	@GetMapping("/admin/products/preview")
	public String previewProducts(Model model) {

		model.addAttribute("products", productService.getAllProducts());
		model.addAttribute("productCount", productService.getProductCount());
		model.addAttribute("activeProductCount", productService.getActiveProductCount());

		return "admin/product_preview";
	}

	/* =====================================
	   商品一覧
	===================================== */
	@GetMapping("/customer/products")

	/* 
	   @RequestParam(name = "category", required = false)
	   ・URLのクエリーパラメーターを受け取る
	   repuired = false
	   ・クエリーパラメーターが指定しなくてもメソッドを実装出来るようにする。
	 */
	public String listProduct(@RequestParam(name = "category", required = false) String category, Model model) {

		//取得した商品一覧を格納
		List<Product> products;

		//DRINKが指定された場合実行
		if ("DRINK".equals(category)) {
			products = productService.getActiveProductsByCategory(ProductCategory.DRINK);

			//FOODが指定された場合実装
		} else if ("FOOD".equals(category)) {
			products = productService.getActiveProductsByCategory(ProductCategory.FOOD);

			//それ以外は、全ての販売中の商品を取得
		} else {
			products = productService.getActiveProducts();

		}

		model.addAttribute("products", products);
		model.addAttribute("category", category);
		model.addAttribute("productCount", products.size());

		return "customer/product_list";
	}

	/* =====================================	
	   商品詳細
	 ===================================== */
	@GetMapping("/customer/products/{id}")

	/*
	 @PathVariable("id") Long id
	 ・URLから取得したIDの値を、変数 id として受け取れるようになる
	 */
	public String showProductDetail(@PathVariable("id") Long id, Model model, HttpServletResponse response,
			HttpSession session) {

		//商品IDを指定して販売中の商品を取得
		Product product = productService.getActiveProductById(id);

		//商品が存在しない場合、または販売停止の場合実装
		if (product == null) {

			/*
			 HTTPレスポンスのステータスコードを404に設定
			 HTTP 404 → 要求されたリソースが見つからないことを表している。
			 */
			response.setStatus(HttpServletResponse.SC_NOT_FOUND);

			//商品が見つからない場合の案内画面を表示
			return "customer/product_not_found";
		}

		//取得したProduct	をThymeleafへ渡します。
		model.addAttribute("product", product);

		Cart cart = cartService.getCart(session);

		model.addAttribute("cartItemCount", cart.getItemCount());
		model.addAttribute("cartTotalQuantity", cart.getTotalQuantity());
		model.addAttribute("cartTotalAmount", cart.getTotalAmount());

		//正常に商品が取得できた場合、商品詳細画面を表示
		return "customer/product_detail";
	}
}
