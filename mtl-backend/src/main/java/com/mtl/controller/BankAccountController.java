package  com.mtl.controller;



import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.mtl.service.BankAccountService;




@RestController
@RequestMapping("/api/v1/bankaccounts")
@CrossOrigin("*")
public class BankAccountController {

    @Autowired
    private BankAccountService bankAccountService;


    // GET FA FINANCIAL
    @GetMapping("/fafinancial")
    public Object getFaFinancial(
            @RequestParam Long employerId,
            @RequestParam String paymentType
    ) {

        return bankAccountService.getFaFinancial(
                employerId,
                paymentType
        );
    }
}