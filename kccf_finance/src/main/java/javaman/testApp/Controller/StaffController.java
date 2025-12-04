package javaman.testApp.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;


@Controller
@RequestMapping("/staff")
public class StaffController {

    @GetMapping("dashboard")
    public String getSidebar() {
        return "Staff/sidebar";
    }

    @GetMapping("/mainpage")
    public String getMainpage() {
        return "Staff/mainpage";
    }

    @GetMapping("/barcode")
    public String getbarcode() {
        return "Staff/scanbarcode";
    }
}
