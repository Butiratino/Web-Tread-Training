package filter;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Locale;

@WebFilter("/*")
public class LocaleFilter implements Filter {
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, 
                        FilterChain chain) throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpSession session = httpRequest.getSession();
        
        // Устанавливаем локаль по умолчанию (русский)
        if (session.getAttribute("lang") == null) {
            session.setAttribute("lang", "ru");
        }
        
        // Меняем язык если пришел параметр
        String lang = httpRequest.getParameter("lang");
        if (lang != null && (lang.equals("ru") || lang.equals("en"))) {
            session.setAttribute("lang", lang);
        }
        
        chain.doFilter(request, response);
    }
}
