package com.Kernova.ERP.config;

import com.Kernova.ERP.domain.model.*;
import com.Kernova.ERP.domain.repository.*;
import com.Kernova.ERP.service.client.ClientService;
import com.Kernova.ERP.service.client.ContactService;
import com.Kernova.ERP.service.contract.ContractService;
import com.Kernova.ERP.service.invoice.InvoiceService;
import com.Kernova.ERP.service.quote.QuoteService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ClientService clientService;
    private final ContactService contactService;
    private final ContractService contractService;
    private final InvoiceService invoiceService;
    private final QuoteService quoteService;
    private final ClientRepository clientRepository;

    public DataInitializer(RoleRepository roleRepository,
                           UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           ClientService clientService,
                           ContactService contactService,
                           ContractService contractService,
                           InvoiceService invoiceService,
                           QuoteService quoteService,
                           ClientRepository clientRepository) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.clientService = clientService;
        this.contactService = contactService;
        this.contractService = contractService;
        this.invoiceService = invoiceService;
        this.quoteService = quoteService;
        this.clientRepository = clientRepository;
    }

    @Override
    public void run(String... args) {
        // 1. Initialize Roles
        Role adminRole = roleRepository.findByName("ADMIN").orElseGet(() -> {
            Role r = new Role();
            r.setName("ADMIN");
            return roleRepository.save(r);
        });

        roleRepository.findByName("EMPLOYEE").orElseGet(() -> {
            Role r = new Role();
            r.setName("EMPLOYEE");
            return roleRepository.save(r);
        });

        roleRepository.findByName("CLIENT").orElseGet(() -> {
            Role r = new Role();
            r.setName("CLIENT");
            return roleRepository.save(r);
        });


        // 2. Initialize Default Admin User
        User adminUser = userRepository.findByEmail("admin@kernova.tn").orElseGet(() -> {
            User user = new User();
            user.setUsername("admin");
            user.setEmail("admin@kernova.tn");
            user.setPassword(passwordEncoder.encode("admin123"));
            user.setStatus("ACTIVE");
            user.setRole(adminRole);
            user.setCreatedAt(LocalDateTime.now());
            return userRepository.save(user);
        });

        // 3. Initialize Sample ERP Data if no clients exist
        if (clientRepository.findAll().isEmpty()) {
            // Client 1
            Client c1 = new Client();
            c1.setUserId(adminUser.getId());
            c1.setCompanyName("Kernova Innovation SAS");
            c1.setEmail("contact@kernova.tn");
            c1.setSector("Informatique & Logiciel");
            c1.setCity("Tunis");
            c1.setCountry("Tunisie");
            c1.setPhone("+216 71 100 200");
            c1.setAddress("Avenue Habib Bourguiba");
            c1.setScore(95);
            Client savedC1 = clientService.createClient(c1);

            // Contact 1
            Contact contact1 = new Contact();
            contact1.setFirstName("Firas");
            contact1.setLastName("Ben Ali");
            contact1.setPosition("Directeur Technique");
            contact1.setEmail("firas@kernova.tn");
            contact1.setPhone("+216 98 123 456");
            contact1.setPrimary(true);
            contactService.addContact(savedC1.getIdClient(), contact1);

            // Contract 1
            Contract contract1 = new Contract();
            contract1.setClientId(savedC1.getIdClient());
            contract1.setAdminId(adminUser.getId());
            contract1.setTitle("Contrat ERP Cloud 2026");
            contract1.setDescription("Déploiement et support mensuel ERP");
            contract1.setAmount(new BigDecimal("15000.00"));
            contract1.setCurrency("TND");
            contract1.setStartDate(LocalDate.now());
            contract1.setEndDate(LocalDate.now().plusYears(1));
            contract1.setStatus("Active");
            Contract savedContract1 = contractService.createContract(contract1);

            // Invoice 1
            invoiceService.createInvoiceFromContract(savedContract1.getIdContract(), new BigDecimal("19.00"));

            // Quote 1
            Quote quote1 = new Quote();
            quote1.setClientId(savedC1.getIdClient());
            quote1.setAdminId(adminUser.getId());
            quote1.setTitle("Devis Extension Module CRM");
            quote1.setAmount(new BigDecimal("3500.00"));
            quote1.setTax(new BigDecimal("665.00"));
            quote1.setDiscount(new BigDecimal("165.00"));
            quote1.setStatus("Draft");
            quote1.setIssueDate(LocalDate.now());
            quote1.setExpirationDate(LocalDate.now().plusDays(30));
            quoteService.createQuote(quote1);

            System.out.println("=================================================");
            System.out.println(" SUCCESS: DataInitializer seeded ERP sample data!");
            System.out.println(" Admin Login: admin@kernova.tn / admin123");
            System.out.println("=================================================");
        }
    }
}
