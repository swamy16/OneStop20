package com.example.onestop20;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.kwabenaberko.newsapilib.models.Article;

import java.util.List;

public class NewsRecyclerAdapter extends RecyclerView.Adapter<NewsRecyclerAdapter.NewsViewHolder> {

    List<Article> articleList;

    NewsRecyclerAdapter(List<Article> articleList) {
        this.articleList = articleList;
    }

    @NonNull
    @Override
    public NewsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.news_recycler_row, parent, false);
        return new NewsViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NewsViewHolder holder, int position) {
        Article article = articleList.get(position);
        holder.titleTextView.setText(article.getTitle());
        holder.sourceTextView.setText(article.getSource().getName());
        
        // Show the date (Formatted)
        if (article.getPublishedAt() != null && article.getPublishedAt().length() >= 10) {
            String date = article.getPublishedAt().substring(0, 10); // Simple YYYY-MM-DD
            holder.dateTextView.setText(date);
        }

        // Use Glide to load the news image
        if (article.getUrlToImage() != null && !article.getUrlToImage().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(article.getUrlToImage())
                    .placeholder(R.drawable.baseline_newspaper_24)
                    .error(R.drawable.baseline_newspaper_24)
                    .into(holder.imageView);
        } else {
            holder.imageView.setImageResource(R.drawable.baseline_newspaper_24);
        }

        // IMPROVEMENT: Open article inside the app using WebView instead of browser
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), ArticleActivity.class);
            intent.putExtra("url", article.getUrl());
            v.getContext().startActivity(intent);
        });
    }

    void updateData(List<Article> data) {
        this.articleList = data;
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return articleList.size();
    }

    class NewsViewHolder extends RecyclerView.ViewHolder {
        TextView titleTextView, sourceTextView, dateTextView;
        ImageView imageView;

        public NewsViewHolder(@NonNull View itemView) {
            super(itemView);
            titleTextView = itemView.findViewById(R.id.article_title);
            sourceTextView = itemView.findViewById(R.id.article_source);
            dateTextView = itemView.findViewById(R.id.article_date);
            imageView = itemView.findViewById(R.id.article_image_view);
        }
    }
}