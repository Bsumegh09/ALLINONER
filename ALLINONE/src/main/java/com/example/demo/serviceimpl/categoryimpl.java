package com.example.demo.serviceimpl;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
//NEW ++++NEW
import com.example.demo.model.Category;
import com.example.demo.repo.categoryrepo;
import com.example.demo.service.CategoryService;
@Service
public class categoryimpl implements CategoryService {

	    @Autowired
	    private  categoryrepo repo;
	    @Override
	    public Category saveCategory(Category category) {
	       
	    	return repo.save(category);
	    }

	    @Override
	    public List<Category> getAllCategory() {
	        return repo.findAll();
	    }

	    @Override
	    public Boolean existCategory(String name) {
	        return repo.existsByName(name);
	    }

		@Override
		public Boolean deleteCategory(int id) {
			// TODO Auto-generated method stub
            Category category=repo.findById(id).orElse(null);
            if(!ObjectUtils.isEmpty(category))
            {
            	repo.delete(category);
            	return true;
            }
			return false;
		}

		@Override
		public Category getCategoryById(int id) {
			Category category=repo.findById(id).orElse(null);
			
			return category;
		}

		@Override
		public List<Category> getAllActiveCategory() {
			List<Category> categories = repo.findByIsActiveTrue();
			return categories;
		}

}
