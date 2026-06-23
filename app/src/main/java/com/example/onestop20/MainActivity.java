package com.example.onestop20;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.button.MaterialButton;
import com.kwabenaberko.newsapilib.NewsApiClient;
import com.kwabenaberko.newsapilib.models.request.EverythingRequest;
import com.kwabenaberko.newsapilib.models.request.TopHeadlinesRequest;
import com.kwabenaberko.newsapilib.models.response.ArticleResponse;
import com.kwabenaberko.newsapilib.models.Article;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "NewsPrefs";
    private static final String KEY_LAST_QUERY = "LastQuery";

    RecyclerView recyclerView;
    NewsRecyclerAdapter adapter;
    List<Article> articleList = new ArrayList<>();
    SwipeRefreshLayout swipeRefreshLayout;
    SearchView searchView;
    MaterialButton logoutButton;
    
    // Default focus for the app
    String currentSearchQuery = "India";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        
        // Resolve ambiguous call error
        super.setContentView(R.layout.activity_main);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize UI components
        searchView = findViewById(R.id.search_view);
        swipeRefreshLayout = findViewById(R.id.swipe_refresh_layout);
        recyclerView = findViewById(R.id.news_recycler_view);
        logoutButton = findViewById(R.id.btn_logout);

        setupCategoryButtons();

        // Logout Logic
        logoutButton.setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            prefs.edit().putBoolean("isLoggedIn", false).apply();
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        });

        // Rubric #4: Storage Toast
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String lastQuery = prefs.getString(KEY_LAST_QUERY, "");
        if (!lastQuery.isEmpty()) {
            Toast.makeText(this, "Welcome back! Last searched: " + lastQuery, Toast.LENGTH_SHORT).show();
        }

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                if (!query.isEmpty()) {
                    currentSearchQuery = query;
                    saveLastQuery(query);
                    fetchNews(currentSearchQuery);
                    searchView.clearFocus();
                }
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (newText.isEmpty()) {
                    currentSearchQuery = "India";
                    fetchNews(currentSearchQuery);
                }
                return false;
            }
        });

        // Pull to refresh logic
        swipeRefreshLayout.setOnRefreshListener(() -> fetchNews(currentSearchQuery));

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NewsRecyclerAdapter(articleList);
        recyclerView.setAdapter(adapter);

        // Initial load
        fetchNews(currentSearchQuery);
    }

    private void setupCategoryButtons() {
        findViewById(R.id.btn_all).setOnClickListener(v -> handleCategoryClick("India"));
        findViewById(R.id.btn_sports).setOnClickListener(v -> handleCategoryClick("India sports"));
        findViewById(R.id.btn_business).setOnClickListener(v -> handleCategoryClick("India business"));
        findViewById(R.id.btn_politics).setOnClickListener(v -> handleCategoryClick("India politics"));
        findViewById(R.id.btn_tech).setOnClickListener(v -> handleCategoryClick("India technology"));
    }

    private void handleCategoryClick(String query) {
        currentSearchQuery = query;
        fetchNews(query);
        searchView.setQuery("", false);
        searchView.clearFocus();
    }

    private void saveLastQuery(String query) {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_LAST_QUERY, query);
        editor.apply();
    }

    void fetchNews(String query) {
        swipeRefreshLayout.setRefreshing(true);
        NewsApiClient newsApiClient = new NewsApiClient(Config.API_KEY);

        String lowQuery = query.toLowerCase();
        boolean isPreset = query.equals("India") || 
                           lowQuery.contains("sports") || 
                           lowQuery.contains("business") || 
                           lowQuery.contains("technology") || 
                           lowQuery.contains("politics");

        // SMART FETCH: Try Top Headlines for freshness first for categories
        if (isPreset) {
            TopHeadlinesRequest.Builder builder = new TopHeadlinesRequest.Builder().country("in");
            
            if (lowQuery.contains("sports")) builder.category("sports");
            else if (lowQuery.contains("business")) builder.category("business");
            else if (lowQuery.contains("technology")) builder.category("technology");
            else if (lowQuery.contains("politics")) {
                builder.category("general");
                builder.q("politics");
            }

            newsApiClient.getTopHeadlines(builder.build(), new NewsApiClient.ArticlesResponseCallback() {
                @Override
                public void onSuccess(ArticleResponse articleResponse) {
                    if (articleResponse.getArticles() != null && !articleResponse.getArticles().isEmpty()) {
                        handleResponse(articleResponse, "Fresh headlines loaded");
                    } else {
                        fetchEverythingSorted(query); // Fallback if headlines are empty
                    }
                }
                @Override
                public void onFailure(Throwable throwable) {
                    fetchEverythingSorted(query);
                }
            });
        } else {
            fetchEverythingSorted(query);
        }
    }

    private void fetchEverythingSorted(String query) {
        NewsApiClient newsApiClient = new NewsApiClient(Config.API_KEY);
        // Ensure India is in the query for regional focus
        String q = query;
        if (!q.toLowerCase().contains("india")) {
            q = "India AND " + q;
        }

        newsApiClient.getEverything(
                new EverythingRequest.Builder()
                        .q(q)
                        .language("en")
                        .sortBy("publishedAt") // Most recent archive first
                        .build(),
                new NewsApiClient.ArticlesResponseCallback() {
                    @Override
                    public void onSuccess(ArticleResponse articleResponse) {
                        handleResponse(articleResponse, "Latest news updated");
                    }
                    @Override
                    public void onFailure(Throwable throwable) {
                        handleError(throwable);
                    }
                }
        );
    }

    private void handleResponse(ArticleResponse articleResponse, String message) {
        runOnUiThread(() -> {
            swipeRefreshLayout.setRefreshing(false);
            List<Article> articles = articleResponse.getArticles();
            if (articles != null && !articles.isEmpty()) {
                adapter.updateData(articles);
                recyclerView.scrollToPosition(0); // Jump to top to see newest articles
                Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(MainActivity.this, "No new articles found.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void handleError(Throwable throwable) {
        runOnUiThread(() -> {
            swipeRefreshLayout.setRefreshing(false);
            Log.e("NEWS_ERROR", "Error: " + throwable.getMessage());
            Toast.makeText(MainActivity.this, "Update failed. Try again.", Toast.LENGTH_SHORT).show();
        });
    }
}
