package javaman.testApp;


import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.RequestCache;
import org.springframework.security.web.savedrequest.SavedRequest;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;


public class AuthenticationSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

    // Initialize RequestCache to interact with the saved request
    private final RequestCache requestCache = new HttpSessionRequestCache();

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws ServletException, IOException {
        
        // 1. Check for and clear unwanted saved requests (the fix for the /error loop)
        SavedRequest savedRequest = requestCache.getRequest(request, response);

        if (savedRequest != null) {
            String targetUrl = savedRequest.getRedirectUrl();
            // If the saved request points back to an error page, remove it from the cache.
            if (targetUrl.contains("/error")) {
                requestCache.removeRequest(request, response);
            }
        }
        
        // 2. Determine if the authenticated user has specific roles
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ROLE_ADMIN"));
        
        boolean isUser = authentication.getAuthorities().stream()
                .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ROLE_USER"));

        // 3. Set the default redirect URL based on role hierarchy (ADMIN takes precedence)
        // If the saved request was cleared in step 1, the super method will use one of these.
        if (isAdmin) {
            // Highest privilege role redirects to the admin dashboard
            setDefaultTargetUrl("/admin");
        } else if (isUser) {
            // General user role redirects to the staff dashboard
            setDefaultTargetUrl("/staff/dashboard");
        } else {
            // Fallback for users with no specific role
            setDefaultTargetUrl("/"); // Redirect to application root as a safe default
        }

        // 4. Call the super method. 
        // This will now use the role-based defaultTargetUrl if the saved request was the /error page.
        super.onAuthenticationSuccess(request, response, authentication);
    }
}


