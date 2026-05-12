package com.bus.security;

import com.bus.beans.Customer;
import com.bus.security.JwtUtil;
import com.bus.service.CustomerRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@RestController
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private MyUserDetailService userDetailService;

    @Autowired
    private CustomerRepo customerRepo;

    // Map to store OTPs temporarily (email -> OTP)
    private Map<String, String> otpStorage = new HashMap<>();

    @PostMapping("/authenticate")
    public Map<String, String> generateToken(@RequestBody AuthRequest authRequest) throws Exception {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authRequest.getEmail(), authRequest.getPassword())
            );
        } catch (Exception ex) {
            throw new Exception("Invalid username/password");
        }
        final UserDetails userDetails = userDetailService.loadUserByUsername(authRequest.getEmail());
        final String token = jwtUtil.generateToken(userDetails);
        
        Map<String, String> response = new HashMap<>();
        response.put("token", token);
        return response;
    }

    @PostMapping("/api/otp/send")
    public String sendOtp(@RequestBody Map<String, String> body) {
        String phone = body.get("phone");
        String otp = String.format("%04d", new Random().nextInt(10000));
        otpStorage.put(phone, otp);
        System.out.println("OTP for " + phone + " is " + otp); // For demonstration
        return "OTP sent successfully! (Check console)";
    }

    @PostMapping("/api/otp/verify")
    public Map<String, Object> verifyOtp(@RequestBody Map<String, String> body, javax.servlet.http.HttpSession session) {
        String phone = body.get("phone");
        String otp = body.get("otp");
        Map<String, Object> response = new HashMap<>();

        if (otpStorage.containsKey(phone) && otpStorage.get(phone).equals(otp)) {
            // Find user by phone
            Customer customer = customerRepo.findAll().stream()
                    .filter(c -> phone.equals(c.getPhone()))
                    .findFirst()
                    .orElse(null);

            if (customer != null) {
                final UserDetails userDetails = userDetailService.loadUserByUsername(customer.getEmail());
                final String token = jwtUtil.generateToken(userDetails);
                session.setAttribute("user", customer);
                response.put("token", token);
                response.put("status", "success");
            } else {
                response.put("status", "User not found, please register");
            }
        } else {
            response.put("status", "Invalid OTP");
        }
        return response;
    }

    @PostMapping("/api/face/verify")
    public Map<String, Object> verifyFace(@RequestBody Map<String, String> body, javax.servlet.http.HttpSession session) {
        // Face identification would typically be handled on the frontend via face-api.js
        // Here we just mock the successful face recognition for a user
        String email = body.get("email");
        Map<String, Object> response = new HashMap<>();
        
        Customer customer = customerRepo.findByEmail(email);
        if (customer != null) {
            final UserDetails userDetails = userDetailService.loadUserByUsername(customer.getEmail());
            final String token = jwtUtil.generateToken(userDetails);
            session.setAttribute("user", customer);
            response.put("token", token);
            response.put("status", "success");
        } else {
            response.put("status", "Face not recognized");
        }
        return response;
    }
}

class AuthRequest {
    private String email;
    private String password;

    public AuthRequest() {}
    public AuthRequest(String email, String password) {
        this.email = email;
        this.password = password;
    }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
