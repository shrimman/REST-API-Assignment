package com.roima.rest_api.Controllers;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.roima.rest_api.DTOs.EmployeeDto;
import com.roima.rest_api.Services.EmployeeService;
import com.roima.rest_api.Validations.OnCreate;
import com.roima.rest_api.Validations.OnUpdate;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/v1/employees")
@RequiredArgsConstructor
@Validated
public class EmployeeController {

    private final EmployeeService employeeService;

    @GetMapping
    public ResponseEntity<List<EmployeeDto>> getAllEmployees() {
        List<EmployeeDto> employees = employeeService.getAllEmployees();
        return ResponseEntity.ok(employees);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmployeeDto> getEmployeeById(@PathVariable Long id) {
        EmployeeDto employee = employeeService.getEmployeesById(id);
        return ResponseEntity.ok(employee);
    }

    @PostMapping
    public ResponseEntity<EmployeeDto> createEmployee(
            @Validated(OnCreate.class) @RequestBody EmployeeDto employeeDTO) {
        EmployeeDto createdEmployee = employeeService.createEmployee(employeeDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdEmployee);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EmployeeDto> updateEmployee(@PathVariable Long id,
            @Validated(OnUpdate.class) @RequestBody EmployeeDto employeeDTO) {
        EmployeeDto updatedEmployee = employeeService.updateEmployee(id, employeeDTO);
        return ResponseEntity.ok(updatedEmployee);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<EmployeeDto> partialUpdateEmployee(@PathVariable Long id,
            @RequestBody EmployeeDto employeeDTO) {
        EmployeeDto updatedEmployee = employeeService.partialUpdateEmployee(id, employeeDTO);
        return ResponseEntity.ok(updatedEmployee);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.ok().build();
    }

    @Value("${file.upload-dir}")
    private String uploadDir;

    @PostMapping("/{employeeId}/upload/image")
    @CacheEvict(value = "images", key = "#employeeId")
    public ResponseEntity<String> uploadImage(
            @PathVariable Long employeeId,
            @RequestParam("file") MultipartFile file) {
        try {
            String filePath = saveImage(file, employeeId);
            return ResponseEntity.ok("Image uploaded successfully for Employee ID: " + employeeId);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error uploading image: " + e.getMessage());
        }
    }

    private String saveImage(MultipartFile file, Long employeeId) throws IOException {
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String originalFilename = file.getOriginalFilename();
        String fileExtension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        String fileName = "Employee_" + employeeId + fileExtension;
        Path filePath = uploadPath.resolve(fileName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        return filePath.toString();
    }

    @GetMapping("/{employeeId}/image")
    @Cacheable(value = "images", key = "#employeeId")
    public ResponseEntity<Resource> getImage(@PathVariable Long employeeId) {
        try {
            String[] extensions = { ".jpg", ".jpeg", ".png", ".gif", ".bmp" };
            Path imagePath = null;

            for (String ext : extensions) {
                Path candidatePath = Paths.get(uploadDir).resolve("Employee_" + employeeId + ext);
                if (Files.exists(candidatePath)) {
                    imagePath = candidatePath;
                    break;
                }
            }

            if (imagePath == null) {
                return ResponseEntity.notFound().build();
            }

            Resource resource = new UrlResource(imagePath.toUri());
            String fileName = imagePath.getFileName().toString();
            String contentType = MediaType.IMAGE_JPEG_VALUE;

            if (fileName.endsWith(".png")) {
                contentType = MediaType.IMAGE_PNG_VALUE;
            } else if (fileName.endsWith(".gif")) {
                contentType = MediaType.IMAGE_GIF_VALUE;
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(resource);
        } catch (MalformedURLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
