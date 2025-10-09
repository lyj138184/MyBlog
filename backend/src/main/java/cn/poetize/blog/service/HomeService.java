package cn.poetize.blog.service;

import cn.poetize.blog.service.dto.ArticleSummaryDTO;
import cn.poetize.blog.service.dto.HomeCategoryGroupDTO;

import java.util.List;

/**
 * 首页业务接口，承载置顶与分组文章等数据的查询。
 */
public interface HomeService {

    List<ArticleSummaryDTO> getTopArticles(int limit);

    /** 查询按分类聚合的文章列表 */
    List<HomeCategoryGroupDTO> getGroupedArticles(int articlesPerCategory);
}
