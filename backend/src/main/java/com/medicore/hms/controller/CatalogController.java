package com.medicore.hms.controller;

import com.medicore.hms.dto.DepartmentView;
import com.medicore.hms.dto.TreatmentView;
import com.medicore.hms.service.CatalogService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class CatalogController {

    private final CatalogService service;

    public CatalogController(CatalogService service) {
        this.service = service;
    }

    @GetMapping("/departments")
    public List<DepartmentView> departments() {
        return service.departments();
    }

    @GetMapping("/treatments")
    public List<TreatmentView> treatments() {
        return service.treatments();
    }
}
