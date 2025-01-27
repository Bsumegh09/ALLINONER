package com.example.demo.Controller;
import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.util.List;
import java.util.UUID;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.model.Category;
import com.example.demo.model.Product;
import com.example.demo.model.UserDtl;
import com.example.demo.service.CartService;
import com.example.demo.service.CategoryService;
import com.example.demo.service.ProductService;
import com.example.demo.service.UserService;
import com.example.demo.util.commanutil;

import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;


@Controller
public class HomeController {
	@Autowired
	private CategoryService cservice;
	@Autowired
	private ProductService pservice;
    @Autowired
    private CartService cartService;
	@Autowired
	private PasswordEncoder passwordEncoder;
	@Autowired
	private UserService uservice;

	@Autowired
	private commanutil commonUtil;
	@GetMapping("/")
	public String index(Model m,@RequestParam(value = "category", defaultValue = "") String category)
		    {   List<Category>categories=cservice.getAllActiveCategory();
		         List<Product>products= pservice.getAllActiveProducts(category);
		         m.addAttribute("categories", categories);
				m.addAttribute("products", products);
				m.addAttribute("paramValue", category);
				return "index";
		    }
	@ModelAttribute
	public void getUserDetails(Principal p, Model m) {
		if (p != null) {
			String email = p.getName();
			UserDtl userDtls = uservice.getUserByEmail(email);
			m.addAttribute("user", userDtls);
//			Integer countCart = cartService.getCountCart(userDtls.getId());
//			m.addAttribute("countCart", countCart);
		}
		

		List<Category> allActiveCategory = cservice.getAllActiveCategory();
		m.addAttribute("categories", allActiveCategory);
	}
		
    @GetMapping("/signin")
    public String login()
    {
    	return"login";
    }
    @GetMapping("/register")
    public String register()
    {
    	return "register";
    }
    @GetMapping("/product")
    public String product(Model m,@RequestParam(value = "category", defaultValue = "") String category)
    {   List<Category>categories=cservice.getAllActiveCategory();
      List<Product>products= pservice.getAllActiveProducts(category);
      m.addAttribute("categories", categories);
		m.addAttribute("products", products);
		m.addAttribute("paramValue", category);
    	return"product";
    }
    @GetMapping("/view")
    public String view()
    {
    	return "view";
    }
    @GetMapping("/product/{id}")
	public String product(@PathVariable int id, Model m) {
		Product productById = pservice.getProductById(id);
		m.addAttribute("product", productById);
		return "view";
	}
    @PostMapping("/saveUser")
    public String saveUser(@ModelAttribute UserDtl user, @RequestParam("img") MultipartFile file, HttpSession session)
			throws IOException {

		String imageName = file.isEmpty() ? "default.jpg" : file.getOriginalFilename();
		user.setProfileImage(imageName);
		UserDtl saveUser = uservice.saveUser(user);

		if (!ObjectUtils.isEmpty(saveUser)) {
			if (!file.isEmpty()) {
				File saveFile = new ClassPathResource("static/images").getFile();

				Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + "profile_img" + File.separator
						+ file.getOriginalFilename());

//				System.out.println(path);
				Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
			}
			session.setAttribute("successmsg", "Register successfully");
		} else {
			session.setAttribute("errormsg", "something wrong on server");
		}

		return "redirect:/register";
	}
    @GetMapping("/forgot-password")
    public String showforgot()
    {
    	return "forgot_password.html";
    }
    

	@PostMapping("/forgot-password")
	public String processForgotPassword(@RequestParam String email, HttpSession session, HttpServletRequest request)
			throws UnsupportedEncodingException, MessagingException {

		UserDtl userByEmail = uservice.getUserByEmail(email);

		if (ObjectUtils.isEmpty(userByEmail)) {
			session.setAttribute("errormsg", "Invalid Email");
		} else {

			String resetToken = UUID.randomUUID().toString();
			uservice.updateUserResetToken(email, resetToken);

			// Generate URL :
			// http://localhost:8080/reset-password?token=sfgdbgfswegfbdgfewgvsrg

			String url = commonUtil.generateUrl(request) + "/reset-password?token=" + resetToken;

			Boolean sendMail =commonUtil.sendMail(url, email);

			if (sendMail) {
				session.setAttribute("successmsg", "Please check your email..Password Reset link sent");
			} else {
				session.setAttribute("errormsg", "Somethong wrong on server ! Email not send");
			}
		}

		return "redirect:/forgot-password";
	}
    @GetMapping("/reset-password")
	public String showResetPassword(@RequestParam String token, HttpSession session, Model m) {

		UserDtl userByToken = uservice.getUserByToken(token);

		if (userByToken == null) {
			m.addAttribute("msg", "Your link is invalid or expired !!");
			return "message";
		}
		m.addAttribute("token", token);
		return "reset_password.html";
	}
	@PostMapping("/reset-password")
	public String resetPassword(@RequestParam String token, @RequestParam String password, HttpSession session,
			Model m) {

		UserDtl userByToken = uservice.getUserByToken(token);
		if (userByToken == null) {
			m.addAttribute("errormsg", "Your link is invalid or expired !!");
			return "message";
		} else {
			userByToken.setPassword(passwordEncoder.encode(password));
			userByToken.setResetToken(null);
			uservice.updateUser(userByToken);
			// session.setAttribute("succMsg", "Password change successfully");
			m.addAttribute("msg", "Password change Successfully");

			return "message";
		}

	}
	@GetMapping("/search")
	public String searchProduct(@RequestParam String ch, Model m) {
		List<Product> searchProducts = pservice.searchProduct(ch);
		m.addAttribute("products", searchProducts);
		List<Category> categories = cservice.getAllActiveCategory();
		m.addAttribute("categories", categories);
		return "product";

	}
	@GetMapping("/movies")
	public String movies()
	{
		return "movies";
	}
} 
