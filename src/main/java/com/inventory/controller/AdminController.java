package com.inventory.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.inventory.entities.BrandSize;
import com.inventory.entities.LiquorBrand;
import com.inventory.entities.User;
import com.inventory.repository.BrandSizeRepository;
import com.inventory.repository.LiquorBrandRepository;
import com.inventory.repository.UserRepository;
import com.inventory.service.BrandService;
import com.inventory.service.BrandSizeService;
import com.inventory.service.UserService;
import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;
    private final BrandService brandService;
    private final BrandSizeRepository brandsizerepo;
    private final LiquorBrandRepository liqbrandrepo;
    private final UserRepository userrepo;
    private final BrandSizeService brandSizeService;

    @GetMapping("/dashboard")
    public String adminDashboard() {
        return "admin-dashboard";
    }

    @GetMapping("/add-bar-owner")
    public String showAddBarOwnerForm(Model model) {
        model.addAttribute("user", new User());
         
        return "add-bar-owner";
    }

    @PostMapping("/save-bar-owner")
    public String saveBarOwner(@ModelAttribute User user) {
        user.setRole("BAR_OWNER");
        userService.saveUser(user);
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/add-brand")
    public String showAddBrandForm(Model model) {
        LiquorBrand brand = new LiquorBrand();
        brand.getSizes().add(new BrandSize()); // for one input row by default
        model.addAttribute("brand", brand);
        return "add-brand";
    }

    @PostMapping("/save-brand")
    public String saveBrand(@ModelAttribute LiquorBrand brand) {
        brandService.saveBrandWithSizes(brand);
        return "redirect:/admin/dashboard";
    }
    
 // View all brands
    /*@GetMapping("/view-brands")
    public String viewBrands(Model model) {
        model.addAttribute("brands", liqbrandrepo.findAll());
        return "view-brands";
    }*/
   /* @GetMapping("/view-brands")
    public String viewBrands(
        @RequestParam(defaultValue = "") String keyword,
        @RequestParam(defaultValue = "0") int page,
        Model model) {

        Page<LiquorBrand> brandPage = liqbrandrepo.findByNameContainingIgnoreCase(keyword, PageRequest.of(page, 5));
        model.addAttribute("brands", brandPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", brandPage.getTotalPages());
        model.addAttribute("keyword", keyword);        

        return "view-brands";
    }*/
    @GetMapping("/view-brands")
    public String viewBrands(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "") String keyword,
            Model model) {

        int pageSize = 5; // You can change page size as needed
        Pageable pageable = PageRequest.of(page, pageSize);

        Page<BrandSize> pageData = brandsizerepo
            .findByBrand_NameContainingIgnoreCaseOrBrand_BrandCodeContainingIgnoreCase(keyword, keyword, pageable);

        model.addAttribute("brandSizes", pageData.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", pageData.getTotalPages());
        model.addAttribute("keyword", keyword);

        return "view-brands";
    }


   /* @GetMapping("/view-brands")
    public String viewBrands(Model model) {
        List<BrandSize> brandSizes = brandsizerepo.findAll(); // or custom join fetch
        model.addAttribute("brandSizes", brandSizes);
        return "view-brands";
    }*/

    


    // View all bars
    @GetMapping("/view-bars")
    public String viewBars(Model model) {
    	List<User> barOwners = userrepo.findByRole("Bar_owner");
        model.addAttribute("bars", barOwners);
        return "view-bars";
    }

    // Edit brand form
    /*@GetMapping("/edit-brand/{id}")
    public String editBrandForm(@PathVariable Long id, Model model) {
        model.addAttribute("brand", liqbrandrepo.findById(id).orElseThrow());
        return "edit-brand";
    }*/
    @GetMapping("/edit-brand/{id}")
    public String showEditBrand(@PathVariable Long id, Model model) {
        Optional<LiquorBrand> brandOpt = liqbrandrepo.findById(id);
        
        if (brandOpt.isPresent()) {
            LiquorBrand brand = brandOpt.get();

            // Make sure sizes are initialized (important for Thymeleaf)
            if (brand.getSizes() == null || brand.getSizes().isEmpty()) {
                // Optionally: add at least one empty size for editing
                List<BrandSize> defaultSizes = new ArrayList<>();
                defaultSizes.add(new BrandSize()); // Dummy size object
                brand.setSizes(defaultSizes);
            } else {
                // Optional: manually touch each BrandSize to ensure they are linked
                for (BrandSize size : brand.getSizes()) {
                    size.setBrand(brand);
                }
            }

            model.addAttribute("brand", brand);
            return "edit-brand";
        } else {
            return "redirect:/admin/view-brands";
        }
    }


    // Update brand
    @PostMapping("/update-brand")
    public String updateBrand(@ModelAttribute LiquorBrand brand) {
        liqbrandrepo.save(brand);
        return "redirect:/admin/view-brands";
    }

    // Delete brand
    @GetMapping("/delete-brand/{id}")
    public String deleteBrand(@PathVariable Long id) {
        liqbrandrepo.deleteById(id);
        return "redirect:/admin/view-brands";
    }
    @GetMapping("/toggle-bar/{id}")
    public String toggleBarStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        User user = userrepo.findById(id).orElseThrow();
        user.setActive(!user.isActive());
        userrepo.save(user);
        redirectAttributes.addFlashAttribute("success", "Bar status updated successfully!");
        return "redirect:/admin/view-bars";
    }
    @GetMapping("/export-brands-pdf")
    public void exportBrandsToPDF(HttpServletResponse response) throws Exception {
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=brands.pdf");

        List<LiquorBrand> brands = liqbrandrepo.findAll();

        Document document = new Document();
        PdfWriter.getInstance(document, response.getOutputStream());
        document.open();
        document.add(new Paragraph("Liquor Brand List"));
        document.add(new Paragraph(" "));

        PdfPTable table = new PdfPTable(3);
        table.addCell("ID");
        table.addCell("Name");
        table.addCell("Type");

        for (LiquorBrand b : brands) {
            table.addCell(String.valueOf(b.getId()));
            table.addCell(b.getName());
            table.addCell(b.getBrandCode());
            
        }

        document.add(table);
        document.close();
    }
 
    @GetMapping("/export-brands-excel")
    public void exportBrandsToExcel(HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=brands.xlsx");

        List<LiquorBrand> brands = liqbrandrepo.findAll();

        XSSFWorkbook workbook = new XSSFWorkbook();
        XSSFSheet sheet = workbook.createSheet("Brands");

        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("ID");
        header.createCell(1).setCellValue("Name");
        header.createCell(2).setCellValue("Type");

        int rowCount = 1;
        for (LiquorBrand brand : brands) {
            Row row = sheet.createRow(rowCount++);
            row.createCell(0).setCellValue(brand.getId());
            row.createCell(1).setCellValue(brand.getName());
            row.createCell(2).setCellValue(brand.getBrandCode());
        }

        workbook.write(response.getOutputStream());
        workbook.close();
    }


}
