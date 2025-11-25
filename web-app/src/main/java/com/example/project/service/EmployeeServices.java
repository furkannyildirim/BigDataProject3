package com.example.project.service;

import com.example.project.entity.Employee;
import com.example.project.repository.EmployeeRepository;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.FSDataOutputStream;
import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Optional;

@Service
public class EmployeeServices {

    @Autowired
    private EmployeeRepository employeeRepository;

    public List<Employee> getAllEmployees() {
        List<Employee> employees = employeeRepository.findAll();
        employees.forEach(employee -> {
            employee.setImagePath("http://127.0.0.1:9870/webhdfs/v1/images/images/" + employee.getImagePath() + "?op=OPEN");
        });
        return employees;
    }


    @Cacheable(value = "employees", key = "#id")
    public Employee getEmployeeById(Integer id) {
        Optional<Employee> emp = employeeRepository.findById(id);
        emp.ifPresent(e -> e.setImagePath("http://127.0.0.1:9870/webhdfs/v1/images/images/" + e.getImagePath() + "?op=OPEN"));

        return emp.orElse(null);
    }

    @CachePut(value = "employees", key = "#employee.empNo")
    public Employee addEmployee(Employee employee, MultipartFile file) throws IOException {
        // 1️⃣ Dosya adını al
        String fileName = file.getOriginalFilename();

        // 2️⃣ Hadoop bağlantı ayarları
        Configuration conf = new Configuration();
        conf.set("fs.defaultFS", "hdfs://localhost:9000/");

        // 3️⃣ Dosyayı Hadoop'a yükle
        try (FileSystem fs = FileSystem.get(conf);
             InputStream in = file.getInputStream();
             FSDataOutputStream out = fs.create(new Path("/images/images/" + fileName), true)) {

            IOUtils.copyBytes(in, out, conf);
        } catch (IOException e) {
            System.out.println("⚠️ HDFS write error!");
            throw e;
        }

        // 4️⃣ DB'ye sadece dosya adını yaz
        employee.setImagePath(fileName);

        Employee saveEmployee = employeeRepository.save(employee);
        saveEmployee.setImagePath("http://127.0.0.1:9870/webhdfs/v1/images/images/" +fileName+ "?op=OPEN");

        // 5️⃣ MySQL'e kaydet
        return saveEmployee;
    }

    @CacheEvict(value = "employees", allEntries = true)
    public void deleteEmployee(Integer empNo) throws IOException {
        // 📌 1️⃣ MySQL'den çalışan kaydını al
        Employee employee = employeeRepository.findById(empNo)
                .orElseThrow(() -> new RuntimeException("Çalışan bulunamadı: " + empNo));

        // 📌 2️⃣ HDFS'teki resim yolunu hazırla
        String fileName = employee.getImagePath();
        if (fileName != null && !fileName.isEmpty()) {
            Configuration conf = new Configuration();
            conf.set("fs.defaultFS", "hdfs://localhost:9000/"); // veya IP adresin
            FileSystem fs = FileSystem.get(conf);
            Path filePath = new Path("/images/images/" + fileName);

            // 📌 3️⃣ Dosya varsa sil
            if (fs.exists(filePath)) {
                fs.delete(filePath, false);
                System.out.println("🗑️ HDFS'ten silindi: " + fileName);
            }
        }

        // 📌 4️⃣ MySQL'den çalışan kaydını sil
        employeeRepository.deleteById(empNo);
    }

    @CacheEvict(value = "employees", allEntries = true) // 🧹 Cache'i temizle
    public void updateEmployee(Integer id, Employee updatedEmployee, MultipartFile file) throws IOException {

        // 📍 1️⃣ Eski çalışan kaydını bul
        Employee existing = employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Çalışan bulunamadı: " + id));

        // ✏️ 2️⃣ Alanları güncelle
        existing.setName(updatedEmployee.getName());
        existing.setJob(updatedEmployee.getJob());
        existing.setManagerId(updatedEmployee.getManagerId());
        existing.setHireDate(updatedEmployee.getHireDate());
        existing.setSalary(updatedEmployee.getSalary());
        existing.setCommission(updatedEmployee.getCommission());
        existing.setDepartment(updatedEmployee.getDepartment());

        // 📸 3️⃣ Yeni bir resim yüklenmişse HDFS'e kaydet
        if (file != null && !file.isEmpty()) {
            String fname = file.getOriginalFilename();

            Configuration conf = new Configuration();
            conf.set("fs.defaultFS", "hdfs://localhost:9000/");

            FileSystem fs = FileSystem.get(conf);
            Path path = new Path("/images/images/" + fname);

            // Dosyayı HDFS'e yaz
            FSDataOutputStream out = fs.create(path, true);
            InputStream in = file.getInputStream();
            IOUtils.copyBytes(in, out, conf);

            // Yeni dosya adını DB'ye yaz
            existing.setImagePath(fname);
        }

        // 💾 4️⃣ Güncellenen çalışanı kaydet
        employeeRepository.save(existing);
    }

}
