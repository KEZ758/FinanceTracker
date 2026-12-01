package kz.KEZ.FinanceTracker.repositories;

import kz.KEZ.FinanceTracker.models.Category;
import kz.KEZ.FinanceTracker.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findAllByUserIsNullOrUser(User user);
    Optional<Category> findByIdAndUser(Long id, User user);

    Optional<Category> findByNameAndUserIsNull(String name);
}
