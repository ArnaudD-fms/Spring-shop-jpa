package fr.fms.spring_shop_jpa;

import fr.fms.spring_shop_jpa.console.AdminConsole;
import fr.fms.spring_shop_jpa.dao.ArticleRepository;
import fr.fms.spring_shop_jpa.dao.CategoryRepository;
import fr.fms.spring_shop_jpa.entities.Article;
import fr.fms.spring_shop_jpa.entities.Category;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.domain.Sort;

@SpringBootApplication
public class SpringShopJpaApplication implements CommandLineRunner {

	private final ArticleRepository articleRepository;
	private final CategoryRepository categoryRepository;
	private final AdminConsole adminConsole;

	public SpringShopJpaApplication(ArticleRepository articleRepository, CategoryRepository categoryRepository, AdminConsole adminConsole) {
		this.articleRepository = articleRepository;
		this.categoryRepository = categoryRepository;
        this.adminConsole = adminConsole;
    }

	public static void main(String[] args) {
		SpringApplication.run(SpringShopJpaApplication.class, args);
	}

	@Override
	public void run(String @NonNull ... args) {
		Category smartphone = categoryRepository.save(new Category("Smartphone"));
		Category tablet = categoryRepository.save(new Category("Tablette"));
		Category pc = categoryRepository.save(new Category("PC"));


		articleRepository.save(new Article("GalaxyS42", "Samsung", 1000,smartphone, "Smartphone haut de gamme"));
		articleRepository.save(new Article("iPhone 28,5 Perfect Pro Max Super", "Apple", 2000, smartphone, "Smartphone cher et compatible avec rien"));
		articleRepository.save(new Article("SpaceTab", "Samsung", 100, tablet, "Une tablette"));
		articleRepository.save(new Article("ePad", "Apple", 99.99, tablet, "Une tablette"));
		articleRepository.save(new Article("R510", "Asus", 2000, pc, "Un PC"));
		articleRepository.save(new Article("F2200X", "MSI", 1000, pc, "Un PC"));

		adminConsole.run();


	}

	private void runExercices() {
		// Exercice 1.1
		for (Article article : articleRepository.findByBrand("Samsung")) {
			System.out.println(article);
		}

		for (Article article : articleRepository.searchArticles("sung", 200)) {
			System.out.println(article);
		}

		// Exercice 1.2
		System.out.println("Récupération de l'article d'id 1 : ");
		System.out.println(articleRepository.findById(1L));
		System.out.println("Récupération de l'article avec le nom : ");
		System.out.println(articleRepository.findByName("ePad"));
		System.out.println("Récupération de tous les articles : ");
		System.out.println(articleRepository.findAll());

		// Exercice 1.3
		System.out.println("Récupération de tous les articles de marque Asus et contenant \"pc\" dans la description : ");
		for (Article article : articleRepository.searchArticles("Asus", "PC")) {
			System.out.println(article);
		}

		// Exercice 1.4
		System.out.println("Suppression de l'article d'id 1");
		articleRepository.deleteById(1L);
		System.out.println(articleRepository.existsById(1L));

		// Exercice 1.5
		Article article = articleRepository.findById(2L).orElseThrow(() -> new RuntimeException("Article introuvable"));
		article.setName("Nouveau nom");
		articleRepository.save(article);
		System.out.println("Modification du nom de l'article d'id 2 : ");
		System.out.println(article);

		// Exercice 1.6
		System.out.println("Catégories affichées dans l'odre croissant : ");
		System.out.println(categoryRepository.findAll(Sort.by(Sort.Direction.ASC, "name")));
		System.out.println("Catégories affichées dans l'odre décroissant : ");
		System.out.println(categoryRepository.findAll(Sort.by(Sort.Direction.DESC, "name")));

		// Exercice 1.7
		System.out.println("Tous les articles de la catégorie \"pc\" : ");
		System.out.println(articleRepository.findByCategoryName("pc"));
	}

}
