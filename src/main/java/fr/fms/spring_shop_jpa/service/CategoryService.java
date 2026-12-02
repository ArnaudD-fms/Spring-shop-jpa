package fr.fms.spring_shop_jpa.service;

import fr.fms.spring_shop_jpa.dao.ArticleRepository;
import fr.fms.spring_shop_jpa.dao.CategoryRepository;
import fr.fms.spring_shop_jpa.entities.Category;

import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ArticleRepository articleRepository;

    public CategoryService(CategoryRepository categoryRepository,
                           ArticleRepository articleRepository) {
        this.categoryRepository = categoryRepository;
        this.articleRepository = articleRepository;
    }

    // Afficher toutes les catégories
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    // Afficher les catégories triées
    public List<Category> getSortedCategories(boolean ascending) {
        Sort sort = ascending
                ? Sort.by("name").ascending()
                : Sort.by("name").descending();

        return categoryRepository.findAll(sort);
    }

    // Afficher les catégories avec pagination
    public Page<Category> getCategoriesByPage(int page, int size) {
        return categoryRepository.findAll(
                PageRequest.of(page, size, Sort.by("id"))
        );
    }

    // Lire une catégorie
    public Category getCategoryById(long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Catégorie introuvable"));
    }

    // Ajouter une catégorie
    public Category addCategory(String name) {
        return categoryRepository.save(new Category(name));
    }

    // Mettre à jour une catégorie
    @Transactional
    public Category updateCategory(long id, String name) {
        Category category = getCategoryById(id);
        category.setName(name);

        return category;
    }

    // Supprimer une catégorie
    @Transactional
    public void deleteCategory(long id) {
        Category category = getCategoryById(id);

        if (articleRepository.existsByCategoryId(id)) {
            throw new IllegalStateException(
                    "Impossible de supprimer une catégorie contenant des articles."
            );
        }

        categoryRepository.delete(category);
    }
}