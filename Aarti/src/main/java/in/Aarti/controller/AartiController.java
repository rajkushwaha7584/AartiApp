package in.Aarti.controller;

import in.Aarti.service.OpenAIService; // 👈 IMPORT THE CORRECT SERVICE
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AartiController {

    private final OpenAIService openAIService; // 👈 CHANGE DEPENDENCY TYPE

    // Inject the service using constructor injection
    public AartiController(OpenAIService openAIService) { // 👈 CHANGE CONSTRUCTOR PARAMETER
        this.openAIService = openAIService;
    }

    @GetMapping("/")
    public String showForm() {
        return "aarti-form"; 
    }

    @PostMapping("/aarti/generate")
    public String generateAarti(@RequestParam("deityName") String deityName, Model model) {
        
        // Call the service to get the generated Aarti or an error message
        String aarti = openAIService.generateAarti(deityName); // 👈 CALL NEW SERVICE VARIABLE
        
        // Add the result to the model for display in the HTML
        model.addAttribute("aartiResult", aarti);
        
        // Return the same view to display the output below the form
        return "aarti-form";
    }
}