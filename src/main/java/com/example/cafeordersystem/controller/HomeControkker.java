package com.example.cafeordersystem.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeControkker {

	@GetMapping("/")
	public String index(Model model) {

		model.addAttribute("siteName", "My Cage Online");
		model.addAttribute("message", "オンラインカフへようこそ");

		return "index";

	}

}
