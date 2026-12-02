package fr.fms.spring_shop_jpa.console;

import fr.fms.spring_shop_jpa.entities.Article;
import fr.fms.spring_shop_jpa.service.ArticleService;
import fr.fms.spring_shop_jpa.service.CategoryService;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.data.domain.Page;

import java.util.Scanner;

@Component
public class AdminConsole implements CommandLineRunner {

    private final ArticleService articleService;
    private final CategoryService categoryService;

    private final Scanner scanner = new Scanner(System.in);

    public AdminConsole(ArticleService articleService,
                        CategoryService categoryService) {
        this.articleService = articleService;
        this.categoryService = categoryService;
    }

    @Override
    public void run(String... args) {

        while (true) {

            System.out.println("""

                ===== ADMINISTRATION E-COMMERCE =====
                1. Gestion des articles
                2. Gestion des catégories
                0. Quitter
                """);

            switch (readInt("Votre choix : ")) {

                case 1 -> articleMenu();

                case 2 -> categoryMenu();

                case 0 -> {
                    System.out.println("Au revoir !");
                    return;
                }

                default -> System.out.println("Choix invalide.");
            }
        }
    }

    // ========================================
    // MENU ARTICLES
    // ========================================

    private void articleMenu() {

        while (true) {

            System.out.println("""

                ===== GESTION DES ARTICLES =====
                1. Afficher tous les articles
                2. Afficher les articles par page
                3. Ajouter un article
                4. Afficher un article
                5. Modifier un article
                6. Supprimer un article
                0. Retour
                """);

            try {
                switch (readInt("Votre choix : ")) {

                    case 1 -> articleService.getAllArticles()
                            .forEach(System.out::println);

                    case 2 -> paginate();

                    case 3 -> addArticle();

                    case 4 -> {
                        long id = readLong("ID de l'article : ");
                        System.out.println(
                                articleService.getArticleById(id)
                        );
                    }

                    case 5 -> updateArticle();

                    case 6 -> {
                        long id = readLong("ID de l'article : ");
                        articleService.deleteArticle(id);
                        System.out.println("Article supprimé.");
                    }

                    case 0 -> {
                        return;
                    }

                    default -> System.out.println("Choix invalide.");
                }

            } catch (RuntimeException e) {
                System.out.println("Erreur : " + e.getMessage());
            }
        }
    }

    // ========================================
    // MENU CATEGORIES
    // ========================================

    private void categoryMenu() {

        while (true) {

            System.out.println("""

                ===== GESTION DES CATEGORIES =====
                1. Ajouter une catégorie
                2. Afficher une catégorie
                3. Modifier une catégorie
                4. Supprimer une catégorie
                5. Afficher les articles d'une catégorie
                0. Retour
                """);

            try {
                switch (readInt("Votre choix : ")) {

                    case 1 -> {
                        String name = readString("Nom : ");
                        System.out.println(
                                categoryService.addCategory(name)
                        );
                    }

                    case 2 -> {
                        long id = readLong("ID de la catégorie : ");
                        System.out.println(
                                categoryService.getCategoryById(id)
                        );
                    }

                    case 3 -> {
                        long id = readLong("ID de la catégorie : ");
                        String name = readString("Nouveau nom : ");

                        System.out.println(
                                categoryService.updateCategory(id, name)
                        );
                    }

                    case 4 -> {
                        long id = readLong("ID de la catégorie : ");
                        categoryService.deleteCategory(id);
                        System.out.println("Catégorie supprimée.");
                    }

                    case 5 -> showArticlesByCategory();

                    case 0 -> {
                        return;
                    }

                    default -> System.out.println("Choix invalide.");
                }

            } catch (RuntimeException e) {
                System.out.println("Erreur : " + e.getMessage());
            }
        }
    }

    // ========================================
    // OPERATIONS ARTICLES
    // ========================================

    private void addArticle() {

        String name = readString("Nom : ");
        String brand = readString("Marque : ");
        double price = readPrice("Prix : ");
        String description = readString("Description : ");

        System.out.println("Catégories disponibles : ");

        categoryService.getAllCategories()
                .forEach(System.out::println);

        long categoryId = readLong("ID de la catégorie : ");

        System.out.println(
                articleService.addArticle(
                        name, brand, price, categoryId, description
                )
        );

        System.out.println("Article ajouté.");
    }

    private void updateArticle() {

        long id = readLong("ID de l'article à modifier : ");

        System.out.println("Article actuel : ");
        System.out.println(articleService.getArticleById(id));

        String name = readString("Nouveau nom : ");
        String brand = readString("Nouvelle marque : ");
        double price = readPrice("Nouveau prix : ");
        String description = readString("Nouvelle description : ");

        categoryService.getAllCategories()
                .forEach(System.out::println);

        long categoryId = readLong("ID de la catégorie : ");

        System.out.println(
                articleService.updateArticle(
                        id, name, brand, price, categoryId, description
                )
        );

        System.out.println("Article modifié.");
    }

    private void showArticlesByCategory() {

        categoryService.getAllCategories()
                .forEach(System.out::println);

        long id = readLong("ID de la catégorie : ");

        articleService.getArticlesByCategory(id)
                .forEach(System.out::println);
    }

    // ========================================
    // PAGINATION GENERIQUE
    // ========================================

    private void paginate() {

        int size = readInt("Nombre d'articles par page : ");
        int pageNumber = 0;

        if (size <= 0) {
            System.out.println("Taille de page invalide.");
            return;
        }

        while (true) {

            Page<Article> page = articleService.getArticlesByPage(
                    pageNumber, size
            );

            if (page.isEmpty()) {
                System.out.println("Aucun article.");
                return;
            }

            page.getContent().forEach(System.out::println);

            System.out.println(
                    "Page " + (pageNumber + 1) + "/" + page.getTotalPages()
            );

            System.out.println("""
            1. Page suivante
            2. Page précédente
            0. Retour
            """);

            switch (readInt("Votre choix : ")) {

                case 1 -> {
                    if (page.hasNext()) {
                        pageNumber++;
                    } else {
                        System.out.println("Vous êtes sur la dernière page.");
                    }
                }

                case 2 -> {
                    if (page.hasPrevious()) {
                        pageNumber--;
                    } else {
                        System.out.println("Vous êtes sur la première page.");
                    }
                }

                case 0 -> {
                    return;
                }

                default -> System.out.println("Choix invalide.");
            }
        }
    }

    // ========================================
    // METHODES DE SAISIE
    // ========================================

    private String readString(String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }

    private int readInt(String message) {
        while (true) {
            try {
                return Integer.parseInt(readString(message));
            } catch (NumberFormatException e) {
                System.out.println("Veuillez saisir un entier.");
            }
        }
    }

    private long readLong(String message) {
        while (true) {
            try {
                return Long.parseLong(readString(message));
            } catch (NumberFormatException e) {
                System.out.println("Veuillez saisir un entier.");
            }
        }
    }

    private double readPrice(String message) {
        while (true) {
            try {
                double price = Double.parseDouble(
                        readString(message).replace(',', '.')
                );

                if (Double.isFinite(price) && price >= 0) {
                    return price;
                }

            } catch (NumberFormatException e) {
                // Nouvelle tentative de saisie
            }

            System.out.println("Veuillez saisir un prix valide.");
        }
    }
}