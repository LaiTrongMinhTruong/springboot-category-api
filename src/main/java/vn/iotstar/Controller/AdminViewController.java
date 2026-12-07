package vn.iotstar.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

import vn.iotstar.service.IStorageService;

@Controller
public class AdminViewController {

    @Autowired
    private IStorageService storageService;

    @GetMapping("/")
    public String home() {
        return "redirect:/admin/categories/ajax";
    }

    @GetMapping("/admin/categories/ajax")
    public String categoryAjaxPage() {
        return "admin/categories/ajax";
    }

    @GetMapping("/admin/products/ajax")
    public String productAjaxPage() {
        return "admin/products/ajax";
    }

    @GetMapping({"/admin/categories/images/{filename:.+}", "/admin/products/images/{filename:.+}"})
    @ResponseBody
    public ResponseEntity<Resource> serveFile(@PathVariable String filename) {
        Resource file = storageService.loadAsResource(filename);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + file.getFilename() + "\"")
                .body(file);
    }
}
