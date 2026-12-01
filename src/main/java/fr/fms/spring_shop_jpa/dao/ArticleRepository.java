package fr.fms.spring_shop_jpa.dao;

import fr.fms.spring_shop_jpa.entities.Article;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ArticleRepository extends JpaRepository<Article, Long> {

    List<Article> findByBrand(String brand);
    List<Article> findByName(String name);

    @Query("select A from Article A where A.brand like %:x% and A.price > :y")
    public List<Article> searchArticles(@Param("x") String kw, @Param("y")double price);

}
