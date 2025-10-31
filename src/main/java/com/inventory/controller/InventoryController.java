package com.inventory.controller;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.inventory.entities.BrandSize;
import com.inventory.entities.InventoryRecord;
import com.inventory.entities.LiquorBrand;
import com.inventory.entities.User;
import com.inventory.repository.BrandSizeRepository;
import com.inventory.repository.UserRepository;
import com.inventory.service.BrandService;
import com.inventory.service.InventoryService;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/bar/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;
    private final BrandService brandService;
    private final BrandSizeRepository brandsizerepo;
    private final UserRepository userrepo;

   /* @GetMapping("/take")
    public String takeInventoryForm(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");

        List<LiquorBrand> brands = brandService.getAllBrands();
        model.addAttribute("brands", brands);
        model.addAttribute("userId", user.getId());
        model.addAttribute("today", LocalDate.now());

        return "inventory-form";
    }*/
    @GetMapping("/take")
    public String takeInventoryForm(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");

        List<LiquorBrand> brands = brandService.getAllBrands();
        Long userId = user.getId();

        // Map of BrandSizeId → Previous Closing Stock
        Map<Long, Integer> openingStockMap = new HashMap<>();

        for (LiquorBrand brand : brands) {
            for (BrandSize size : brand.getSizes()) {
                Integer opening = inventoryService
                                    .getLastClosingStock(userId, size.getId())
                                    .orElse(0);
                openingStockMap.put(size.getId(), opening);
            }
        }

        model.addAttribute("brands", brands);
        model.addAttribute("openingStockMap", openingStockMap);
        model.addAttribute("userId", userId);
        model.addAttribute("today", LocalDate.now());

        return "inventory-form";
    }


    @PostMapping("/save")
    public String saveInventory(@RequestParam Long userId,
                                @RequestParam Long brandSizeId,
                                @RequestParam int openingStock,
                                @RequestParam int receivedStock,
                                @RequestParam int closingStock) {

        /*InventoryRecord record = new InventoryRecord();
        record.setUser(new User(userId, null, null, null, null));
        record.setBrandSize(new BrandSize(brandSizeId, null, 0, 0, 0, 0,0,0, null));
        record.setDate(LocalDate.now());
        record.setOpeningStock(openingStock);
        record.setReceivedStock(receivedStock);
        record.setClosingStock(closingStock);

        inventoryService.saveOrUpdateRecord(record);
        return "redirect:/bar/inventory/take";*/
    	BrandSize brandSize = brandsizerepo.findById(brandSizeId)
    		    .orElseThrow(() -> new RuntimeException("BrandSize not found"));

    		User user = userrepo.findById(userId)
    		    .orElseThrow(() -> new RuntimeException("User not found"));

    		InventoryRecord record = new InventoryRecord();
    		record.setUser(user);
    		record.setBrandSize(brandSize);
    		record.setDate(LocalDate.now());
    		record.setOpeningStock(openingStock);
    		record.setReceivedStock(receivedStock);
    		record.setClosingStock(closingStock);

    		inventoryService.saveOrUpdateRecord(record);
    		return "redirect:/bar/inventory/take";

    }
    @GetMapping("/view")
    public String viewTodayInventory(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";  // Ensure user is logged in
        }

        Long userId = user.getId();
        LocalDate today = LocalDate.now();

        List<InventoryRecord> inventoryRecords = inventoryService.getRecordsForUserAndDate(userId, today);
        
        model.addAttribute("today", today);
        model.addAttribute("inventoryRecords", inventoryRecords);
        
        return "view-inventory";  // Thymeleaf template name
    }

}

