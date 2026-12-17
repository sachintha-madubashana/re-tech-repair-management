package io.github.sachintha_madubashana.retech.retechrepairmanagement.service;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.*;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.hibernate.*;
import lombok.Getter;

public class AppServices {

    @Getter(lazy = true)
    private static final AppServices instance = new AppServices();
    @Getter
    private final AuthenticationService authenticationService;
    @Getter
    private final CustomerService customerService;
    @Getter
    private final DeviceTypeService deviceTypeService;
    @Getter
    private final TechnicianService technicianService;
    @Getter
    private final RepairRecordService repairRecordService;
    @Getter
    private final DashboardService dashboardService;
    @Getter
    private final SparePartService sparePartService;
    @Getter
    private final SparePartCategoryService sparePartCategoryService;
    @Getter
    private final SparePartAllocationService sparePartAllocationService;
    @Getter
    private final InvoiceService invoiceService;
    @Getter
    private final PaymentMethodService paymentMethodService;
    @Getter
    private final ReportService reportService;

    private AppServices() {
        UserRepository userRepository = new HibernateUserRepository();
        CustomerRepository customerRepository = new CustomerRepositoryImpl();
        DeviceTypeRepository deviceTypeRepository = new DeviceTypeRepositoryImpl();
        TechnicianRepository technicianRepository = new TechnicianRepositoryImpl();
        RepairRepository repairRepository = new RepairRepositoryImpl();
        SparePartRepository sparePartRepository = new SparePartRepositoryImpl();
        SparePartCategoryRepository sparePartCategoryRepository = new SparePartCategoryRepositoryImpl();
        SparePartAllocationRepository sparePartAllocationRepository = new SparePartAllocationRepositoryImpl();
        InvoiceRepository invoiceRepository = new InvoiceRepositoryImpl();
        PaymentMethodRepository paymentMethodRepository = new PaymentMethodRepositoryImpl();

        authenticationService = new AuthenticationService(userRepository);
        customerService = new CustomerService(customerRepository);
        deviceTypeService = new DeviceTypeService(deviceTypeRepository);
        technicianService = new TechnicianService(technicianRepository);
        repairRecordService = new RepairRecordService(repairRepository);
        sparePartService = new SparePartService(sparePartRepository);
        sparePartCategoryService = new SparePartCategoryService(sparePartCategoryRepository);
        sparePartAllocationService = new SparePartAllocationService(sparePartAllocationRepository);
        paymentMethodService = new PaymentMethodService(paymentMethodRepository);
        reportService = new ReportService(invoiceRepository);
        invoiceService = new InvoiceService(invoiceRepository, sparePartAllocationService, reportService);
        dashboardService = new DashboardService(customerService, repairRecordService, sparePartService, invoiceService);
    }
}
