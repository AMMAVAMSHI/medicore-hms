package com.medicore.hms.service;

import com.medicore.hms.dto.DepartmentView;
import com.medicore.hms.dto.TreatmentView;
import com.medicore.hms.repository.DepartmentRepository;
import com.medicore.hms.repository.TreatmentRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CatalogService {
    private final DepartmentRepository departments;
    private final TreatmentRepository treatments;

    public CatalogService(DepartmentRepository departments, TreatmentRepository treatments) {
        this.departments = departments;
        this.treatments = treatments;
    }

    public List<DepartmentView> departments() {
        return departments.findAll().stream()
                .map(d -> new DepartmentView(d.getId(), d.getName(), d.getDescription()))
                .toList();
    }

    public List<TreatmentView> treatments() {
        return treatments.findAll().stream()
                .map(t -> new TreatmentView(t.getId(), t.getName(), t.getDescription(), t.getPrice(),
                        t.getDepartment().getId(), t.getDepartment().getName()))
                .toList();
    }
}
