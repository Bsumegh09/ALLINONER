package com.example.demo.serviceimpl;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.model.Product;
import com.example.demo.repo.Productrepo;
import com.example.demo.service.ProductService;

@Service
public class ProductServiceimpl  implements ProductService{
    @Autowired   
	private Productrepo repo ;
    
	public ProductServiceimpl(Productrepo repo) {
		super();
		this.repo = repo;
	}
	@Override
	public Product saveProduct(Product product) {
		// TODO Auto-generated method stub
		return repo.save(product);
	}
	@Override
	public List<Product> getAllProducts() {
		// TODO Auto-generated method stub
		return repo.findAll();
	}
	@Override
	public Boolean deleteProduct(Integer id) {
		Product product =repo.findById(id).orElse(null);
		if(!ObjectUtils.isEmpty(product)) {
			repo.delete(product);
			return true;
		}
		return false;
	}
	@Override
	public Product getProductById(Integer id) {
		// TODO Auto-generated method stub
		Product product = repo.findById(id).orElse(null);
		return product;
	}
	@Override
	public Product updateProduct(Product product, MultipartFile image) {
		// TODO Auto-generated method stub
		Product dbProduct = getProductById(product.getId());
        
		String imageName = image.isEmpty() ? dbProduct.getImagefile() : image.getOriginalFilename();
		//String imageName = image.isEmpty() ? dbProduct.getImage() : image.getOriginalFilename();
		dbProduct.setTitle(product.getTitle());
		dbProduct.setDescription(product.getDescription());
		dbProduct.setCategory(product.getCategory());
		dbProduct.setPrice(product.getPrice());
		dbProduct.setStock(product.getStock());
		dbProduct.setImagefile(imageName);
		dbProduct.setIsActive(product.getIsActive());
		dbProduct.setDiscount(product.getDiscount());
		dbProduct.setIsActive(product.getIsActive());

		// 5=100*(5/100); 100-5=95
		Double disocunt = product.getPrice() * (product.getDiscount() / 100.0);
		Double discountPrice = product.getPrice() - disocunt;
		dbProduct.setDiscountprice(discountPrice);
       
		Product updateProduct =repo.save(dbProduct);

		if (!ObjectUtils.isEmpty(updateProduct)) {

			if (!image.isEmpty()) {

				try {
					File saveFile = new ClassPathResource("static/images").getFile();

					Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + "product_img" + File.separator
							+ image.getOriginalFilename());
					Files.copy(image.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);

				} catch (Exception e) {
					e.printStackTrace();
				}
			}
			return product;
		}
		return null;
	}
	@Override
	public List<Product> getAllActiveProducts(String category) {
		// TODO Auto-generated method stub
		List<Product> products = null;
		if (ObjectUtils.isEmpty(category)) {
			products = repo.findByIsActiveTrue();
		}else {
			products=repo.findByCategory(category);
			
		}

		return products;
	}
	@Override
	public List<Product> searchProduct(String ch) {
		return repo.findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(ch, ch);
	}
	

}
