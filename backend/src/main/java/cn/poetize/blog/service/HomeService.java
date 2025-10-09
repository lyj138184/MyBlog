package cn.poetize.blog.service;

import cn.poetize.blog.service.dto.ArticleSummaryDTO;

import java.util.List;

public interface HomeService {

    List<ArticleSummaryDTO> getTopArticles(int limit);
}

