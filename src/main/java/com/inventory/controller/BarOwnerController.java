package com.inventory.controller;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.inventory.entities.User;
import com.inventory.repository.BrandSizeRepository;
import com.inventory.service.BrandService;
import com.inventory.service.InventoryService;
import com.inventory.service.UserPriceService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/bar")
public class BarOwnerController {
	@Autowired
	private BrandService brandService;
	@Autowired
	private UserPriceService userPriceService;
	@Autowired
	private InventoryService inventoryService;

	@Autowired
	private BrandSizeRepository brandsizerepo;

	// Bar Owner Dashboard
	@GetMapping("/dashboard")
	public String barDashboard(Model model, HttpSession session) {
		Long userId = ((User) session.getAttribute("loggedInUser")).getId();

		model.addAttribute("brandCount", brandService.count());
		model.addAttribute("priceSetCount", userPriceService.countByUser(userId));
		model.addAttribute("todayInventoryCount", inventoryService.countByUserAndDate(userId, LocalDate.now()));
		 
		return "bar-dashboard";
	}

	// Set Selling Price Page
	@GetMapping("/set-price")
	public String showSetPricePage(Model model, HttpSession session) {
		Long userId = ((User) session.getAttribute("loggedInUser")).getId();

		model.addAttribute("brandSizes", brandService.getAllBrands());
		// Controller (correct usage)
		model.addAttribute("brandSizes", brandsizerepo.findAll());

		model.addAttribute("userId", userId);
		return "set-price";
	}
	
	 @PostMapping("/save-price")
	    public String saveSellingPrice(
	            @RequestParam Long userId,
	            @RequestParam Long brandSizeId,
	            @RequestParam Double sellingPrice) {

	        userPriceService.saveUserPrice2(userId, brandSizeId, sellingPrice);
	        return "redirect:/bar/dashboard";

	    }

	// Take Inventory Page
	@GetMapping("/take-inventory")
	public String takeInventoryRedirect() {
		return "redirect:inventory/take";
	}

	// View Inventory Page
	/*@GetMapping("/view-inventory")
	public String viewInventoryPage(Model model, HttpSession session) {
		Long userId = ((User) session.getAttribute("loggedInUser")).getId();

		model.addAttribute("inventoryRecords", inventoryService.getTodayRecords(userId));
		model.addAttribute("today", LocalDate.now());
		return "view-inventory";
	}*/
	@GetMapping("/view-inventory")
	public String viewInventoryPage(Model model, HttpSession session) {
	    User user = (User) session.getAttribute("loggedInUser");
	    if (user == null) {
	        return "redirect:/login"; // or handle it gracefully
	    }

	    Long userId = user.getId();
	    model.addAttribute("inventoryRecords", inventoryService.getTodayRecords(userId));
	    model.addAttribute("today", LocalDate.now());
	    return "view-inventory";
	}


	// Future: Bill Page
	@GetMapping("/create-bill")
	public String createBillPage(Model model) {
		model.addAttribute("brandSizes", brandsizerepo.findAll());
		return "create-bill";
	}

}
