package com.example.project.controller;

import com.example.project.entity.Expense;
import com.example.project.service.SparkExpenseService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/expenses")
public class ExpenseController {

    private final SparkExpenseService sparkExpenseService;

    // Spark servisini buraya bağlıyoruz (Dependency Injection)
    public ExpenseController(SparkExpenseService sparkExpenseService) {
        this.sparkExpenseService = sparkExpenseService;
    }

    // HTTP GET İsteği: http://localhost:8080/expenses/report?userId=7839
    @GetMapping("/report")
    public String showEmployeeReport(@RequestParam("userId") int userId, Model model) {

        // 1. Spark ile Harcama Listesini Çek
        List<Expense> expenseList = sparkExpenseService.getExpensesForUser(userId);

        // 2. Spark ile Toplam Tutarı Hesapla
        double totalAmount = sparkExpenseService.calculateTotalExpense(userId);

        // 3. Verileri HTML sayfasına gönder
        model.addAttribute("userId", userId);
        model.addAttribute("expenses", expenseList);
        model.addAttribute("totalExpense", totalAmount);

        // "report.html" sayfasına git
        return "report";
    }
}