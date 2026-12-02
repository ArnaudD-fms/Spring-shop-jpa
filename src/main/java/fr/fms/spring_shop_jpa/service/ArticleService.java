package fr.fms.spring_shop_jpa.service;

import fr.fms.spring_shop_jpa.dao.ArticleRepository;
import fr.fms.spring_shop_jpa.dao.CategoryRepository;

import fr.fms.spring_shop_jpa.entities.Article;
import fr.fms.spring_shop_jpa.entities.Category;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ArticleService {

    private final ArticleRepository articleRepository;
    private final CategoryRepository categoryRepository;

    public ArticleService(ArticleRepository articleRepository,
                          CategoryRepository categoryRepository) {
        this.articleRepository = articleRepository;
        this.categoryRepository = categoryRepository;
    }

    // Afficher tous les articles
    public List<Article> getAllArticles() {
        return articleRepository.findAll();
    }

    // Afficher les articles avec pagination
    public Page<Article> getArticlesByPage(int page, int size) {
        return articleRepository.findAll(
                PageRequest.of(page, size, Sort.by("id"))
        );
    }

    // Lire un article
    public Article getArticleById(long id) {
        return articleRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Article introuvable"));
    }

    // Ajouter un article
    @Transactional
    public Article addArticle(String name, String brand,
                              double price, long categoryId,
                              String description) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Catégorie introuvable"));

        Article article = new Article(
                name, brand, price, category, description
        );

        return articleRepository.save(article);
    }

    // Mettre à jour un article
    @Transactional
    public Article updateArticle(long id, String name,
                                 String brand, double price,
                                 long categoryId, String description) {

        Article article = getArticleById(id);

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Catégorie introuvable"));

        article.setName(name);
        article.setBrand(brand);
        article.setPrice(price);
        article.setCategory(category);
        article.setDescription(description);

        return article;
    }

    // Supprimer un article
    @Transactional
    public void deleteArticle(long id) {
        Article article = getArticleById(id);
        articleRepository.delete(article);
    }

    // Afficher tous les articles d'une catégorie
    public List<Article> getArticlesByCategory(long categoryId) {

        if (!categoryRepository.existsById(categoryId)) {
            throw new IllegalArgumentException(
                    "Catégorie introuvable"
            );
        }

        return articleRepository.findByCategoryId(categoryId);
    }
}