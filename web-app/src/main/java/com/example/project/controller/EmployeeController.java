package com.example.project.controller;

import com.example.project.entity.Department;
import com.example.project.entity.Employee;
import com.example.project.repository.DepartmentRepository;
import com.example.project.repository.EmployeeRepository;
import com.example.project.service.EmployeeServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/employee")
public class EmployeeController {

    @Autowired
    private EmployeeServices employeeServices;
    @Autowired
    private DepartmentRepository departmentRepository;
    @Autowired
    private EmployeeRepository employeeRepository;

    @GetMapping(path = "/list")
    public String getAllEmployees(Model model) {
        List<Employee> employees = employeeServices.getAllEmployees();
        model.addAttribute("emps", employees);

        return "list";
    }

    @GetMapping(path = "/list/{id}")
    public  String getEmployeeById(@PathVariable (name = "id") Integer id , Model model) {
        Employee employee = employeeServices.getEmployeeById(id);
        model.addAttribute("e", employee);
        return "emp";

    }

    @GetMapping("/add")
    public String addEmployee(Model model) {
        model.addAttribute("employee", new Employee());
        model.addAttribute("departments", departmentRepository.findAll());
        return "add";
    }

    @PostMapping("/add")
    public String addEmployee(@ModelAttribute Employee employee, @RequestParam("departmentId") int departmentId,@RequestParam("img") MultipartFile file) throws IOException {


        Department dept = departmentRepository.findById(departmentId).orElse(null);
        employee.setDepartment(dept);

        employeeServices.addEmployee(employee, file);


        return "redirect:/employee/list";
    }

    @PostMapping("/delete/{id}")
    public String deleteEmployee(@PathVariable("id") Integer id,
                                 RedirectAttributes redirectAttributes) throws IOException {
        System.out.println("📢 Controller delete metodu tetiklendi. ID = " + id);
        employeeServices.deleteEmployee(id);
        redirectAttributes.addFlashAttribute("success", "Kayıt başarıyla silindi ✅");
        return "redirect:/employee/list";
    }

    @GetMapping("/update/{id}")
    public String showUpdateForm(@PathVariable("id") Integer id, Model model) {
        Employee employee = employeeServices.getEmployeeById(id);
        model.addAttribute("employee", employee);
        model.addAttribute("departments", departmentRepository.findAll());
        return "update";  // update.html sayfasına yönlendirecek
    }

    // 💾 Güncelleme işlemini yapmak için POST isteği
    @PostMapping("/update/{id}")
    public String updateEmployee(
            @PathVariable("id") Integer id,
            @ModelAttribute Employee employee,
            @RequestParam("departmentId") int departmentId,
            @RequestParam(value = "img", required = false) MultipartFile file,
            RedirectAttributes redirectAttributes) throws IOException {

        Department dept = departmentRepository.findById(departmentId).orElse(null);
        employee.setDepartment(dept);

        employeeServices.updateEmployee(id, employee, file);

        redirectAttributes.addFlashAttribute("success", "✅ Kayıt başarıyla güncellendi!");
        return "redirect:/employee/list";
    }


}
