package kz.KEZ.FinanceTracker.service;

import jakarta.transaction.Transactional;
import kz.KEZ.FinanceTracker.models.Category;
import kz.KEZ.FinanceTracker.models.User;
import kz.KEZ.FinanceTracker.repositories.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @Autowired
    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> getUserCategories(User user) {
        return categoryRepository.findAllByUserIsNullOrUser(user);
    }

    public Category createCategory(String name, User user) {
        Category category = new Category(name, user);
        return categoryRepository.save(category);
    }

    public Optional<Category> findByIdAndUserOrSystem(Long categoryId, User user) {
        return categoryRepository.findById(categoryId)
                .filter(c -> c.getUser() == null || c.getUser().getId().equals(user.getId()));
    }

    public Optional<Category> findById(Long id) {
        return categoryRepository.findById(id);
    }

    @Transactional
    public Category getOrCreateSystemCategory(String name) {
        return categoryRepository.findByNameAndUserIsNull(name)
                .orElseGet(() -> categoryRepository.save(new Category(name, null)));
    }
}
