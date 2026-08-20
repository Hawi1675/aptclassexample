package com.example.linearlayout2.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.LinearLayout;
import android.widget.Button;
import android.widget.Toast;
import android.view.View;
import android.app.AlertDialog;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.linearlayout2.databinding.ActivityUserDashboardBinding;
import com.google.firebase.auth.FirebaseAuth;

public class userDashboard extends AppCompatActivity {

    private ActivityUserDashboardBinding binding;
    private boolean hasResumedOnce = false;
    private boolean announcementsBuilt = false;
    private boolean gamesBuilt = false;

    @Override protected void onPause() { super.onPause(); persistCards(binding.gamesContent, "games"); persistCards(binding.newsContent, "news"); }

    private void persistCards(android.widget.LinearLayout content, String key) { if (content == null) return; android.content.SharedPreferences.Editor e=getSharedPreferences("dashboard_content",MODE_PRIVATE).edit(); int n=0; int start=key.equals("games")?5:2; for(int i=start;i<content.getChildCount();i++){View v=content.getChildAt(i); if(v instanceof TextView && !(v instanceof Button)){String text=((TextView)v).getText().toString(); if(text.length()>20){e.putString(key+"_"+n,text);n++;}}} e.putInt(key+"_count",n).apply(); }
    private void restoreCards(android.widget.LinearLayout content, String key, int start) { android.content.SharedPreferences p=getSharedPreferences("dashboard_content",MODE_PRIVATE); int n=p.getInt(key+"_count",0); int j=0; for(int i=start;i<content.getChildCount()&&j<n;i++){View v=content.getChildAt(i);if(v instanceof TextView){((TextView)v).setText(p.getString(key+"_"+j,""));j++;}} }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityUserDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        AdminPhotoManager.attach(this, binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.cardBasketball.setOnClickListener(v -> startGenderSelection("Basketball"));
        binding.cardHockey.setOnClickListener(v -> startGenderSelection("Hockey"));
        binding.cardFootball.setOnClickListener(v -> startGenderSelection("Football"));
        binding.cardRugby.setOnClickListener(v -> startGenderSelection("Rugby"));
        binding.cardSwimming.setOnClickListener(v -> startGenderSelection("Swimming"));
        binding.cardMartialArts.setOnClickListener(v -> startGenderSelection("Martial Arts"));

        binding.tabHome.setOnClickListener(v -> selectTab(binding.tabHome, "Home"));
        binding.tabSports.setOnClickListener(v -> selectTab(binding.tabSports, "Sports"));
        binding.tabGames.setOnClickListener(v -> selectTab(binding.tabGames, "Games"));
        binding.tabNews.setOnClickListener(v -> selectTab(binding.tabNews, "News"));
        binding.quickSportsDb.setOnClickListener(v -> binding.tabSports.performClick());
        binding.quickGames.setOnClickListener(v -> binding.tabSports.performClick());
        binding.quickStandings.setOnClickListener(v -> Toast.makeText(this, "Standings are available from a sport page", Toast.LENGTH_SHORT).show());
        binding.quickTraining.setOnClickListener(v -> Toast.makeText(this, "Training schedule coming soon", Toast.LENGTH_SHORT).show());

        boolean admin = FirebaseAuth.getInstance().getCurrentUser() != null && "wenwahawi@gmail.com".equalsIgnoreCase(FirebaseAuth.getInstance().getCurrentUser().getEmail());
        binding.addGameButton.setVisibility(admin ? View.VISIBLE : View.GONE);
        binding.deleteGameButton.setVisibility(admin ? View.VISIBLE : View.GONE);
        binding.addNewsButton.setVisibility(admin ? View.VISIBLE : View.GONE);
        binding.deleteNewsButton.setVisibility(admin ? View.VISIBLE : View.GONE);
        binding.addGameButton.setOnClickListener(v -> editGame());
        binding.addNewsButton.setOnClickListener(v -> editContent("Add news", binding.newsContent));
        binding.deleteGameButton.setOnClickListener(v -> deleteContent(binding.gamesContent));
        binding.deleteNewsButton.setOnClickListener(v -> deleteContent(binding.newsContent));
        binding.editNewsButton.setOnClickListener(v -> editNews());

        buildFeaturedGames();
        showHomePage();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (hasResumedOnce) {
            showHomePage();
        }
        hasResumedOnce = true;
    }

    @Override
    public void onBackPressed() {
        if (binding.homeContent.getVisibility() != View.VISIBLE) {
            showHomePage();
        } else {
            super.onBackPressed();
        }
    }

    private void selectTab(TextView selected, String tabName) {
        binding.tabHome.setTextColor(getColor(com.example.linearlayout2.R.color.onSurfaceVariant));
        binding.tabSports.setTextColor(getColor(com.example.linearlayout2.R.color.onSurfaceVariant));
        binding.tabGames.setTextColor(getColor(com.example.linearlayout2.R.color.onSurfaceVariant));
        binding.tabNews.setTextColor(getColor(com.example.linearlayout2.R.color.onSurfaceVariant));
        selected.setTextColor(getColor(com.example.linearlayout2.R.color.primary));
        if (tabName.equals("Home")) {
            showHomePage();
        } else if (tabName.equals("Sports")) {
            showSportsPage();
        } else if (tabName.equals("Games")) {
            showGamesPage();
        } else if (tabName.equals("News")) {
            showNewsPage();
        } else {
            showBlankPage();
        }
    }

    private void showSportsPage() {
        binding.tabHome.setTextColor(getColor(com.example.linearlayout2.R.color.onSurfaceVariant));
        binding.tabSports.setTextColor(getColor(com.example.linearlayout2.R.color.primary));
        binding.tabGames.setTextColor(getColor(com.example.linearlayout2.R.color.onSurfaceVariant));
        binding.tabNews.setTextColor(getColor(com.example.linearlayout2.R.color.onSurfaceVariant));
        binding.txtTitle.setVisibility(View.VISIBLE);
        binding.txtTitle.setText("Select a Sport");
        binding.welcomeName.setVisibility(View.GONE);
        binding.homeContent.setVisibility(View.GONE);
        binding.gamesContent.setVisibility(View.GONE);
        binding.newsContent.setVisibility(View.GONE);
        int visible = View.VISIBLE;
        binding.cardBasketball.setVisibility(visible);
        binding.cardHockey.setVisibility(visible);
        binding.cardFootball.setVisibility(visible);
        binding.cardRugby.setVisibility(visible);
        binding.cardSwimming.setVisibility(visible);
        binding.cardMartialArts.setVisibility(visible);
        binding.addGameButton.setVisibility(View.GONE); binding.deleteGameButton.setVisibility(View.GONE); binding.addNewsButton.setVisibility(View.GONE); binding.deleteNewsButton.setVisibility(View.GONE);
        binding.editNewsButton.setVisibility(View.GONE);
    }

    private void showHomePage() {
        binding.tabHome.setTextColor(getColor(com.example.linearlayout2.R.color.primary));
        binding.tabSports.setTextColor(getColor(com.example.linearlayout2.R.color.onSurfaceVariant));
        binding.tabGames.setTextColor(getColor(com.example.linearlayout2.R.color.onSurfaceVariant));
        binding.tabNews.setTextColor(getColor(com.example.linearlayout2.R.color.onSurfaceVariant));
        binding.txtTitle.setVisibility(View.VISIBLE);
        binding.txtTitle.setText("Welcome back,");
        binding.welcomeName.setText(getUserFirstName());
        binding.welcomeName.setVisibility(View.VISIBLE);
        binding.homeContent.setVisibility(View.VISIBLE);
        binding.gamesContent.setVisibility(View.GONE);
        binding.newsContent.setVisibility(View.GONE);
        // Keep only the quick access controls and featured-game heroes on Home.
        for (int i = 6; i < binding.homeContent.getChildCount(); i++) {
            binding.homeContent.getChildAt(i).setVisibility(View.GONE);
        }
        if (binding.homeContent.getChildCount() > 4) {
            binding.homeContent.getChildAt(3).setVisibility(View.VISIBLE);
            binding.homeContent.getChildAt(4).setVisibility(View.GONE);
        }
        binding.featuredGamesContainer.setVisibility(View.VISIBLE);
        binding.cardBasketball.setVisibility(View.GONE);
        binding.cardHockey.setVisibility(View.GONE);
        binding.cardFootball.setVisibility(View.GONE);
        binding.cardRugby.setVisibility(View.GONE);
        binding.cardSwimming.setVisibility(View.GONE);
        binding.cardMartialArts.setVisibility(View.GONE);
        binding.addGameButton.setVisibility(View.GONE); binding.deleteGameButton.setVisibility(View.GONE); binding.addNewsButton.setVisibility(View.GONE); binding.deleteNewsButton.setVisibility(View.GONE);
        binding.editNewsButton.setVisibility(View.GONE);
    }

    private String getUserFirstName() {
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            String displayName = FirebaseAuth.getInstance().getCurrentUser().getDisplayName();
            if (displayName != null && !displayName.trim().isEmpty()) {
                return displayName.trim().split("\\s+")[0];
            }

            String email = FirebaseAuth.getInstance().getCurrentUser().getEmail();
            if (email != null && email.contains("@")) {
                String firstName = email.substring(0, email.indexOf('@')).replace('.', ' ').replace('_', ' ');
                return capitalize(firstName.trim().split("\\s+")[0]);
            }
        }
        return "Student";
    }

    private String capitalize(String value) {
        if (value.isEmpty()) return "Student";
        return value.substring(0, 1).toUpperCase() + value.substring(1).toLowerCase();
    }

    private void showBlankPage() {
        binding.txtTitle.setVisibility(View.GONE);
        binding.welcomeName.setVisibility(View.GONE);
        binding.homeContent.setVisibility(View.GONE);
        binding.gamesContent.setVisibility(View.GONE);
        binding.newsContent.setVisibility(View.GONE);
        binding.cardBasketball.setVisibility(View.GONE);
        binding.cardHockey.setVisibility(View.GONE);
        binding.cardFootball.setVisibility(View.GONE);
        binding.cardRugby.setVisibility(View.GONE);
        binding.cardSwimming.setVisibility(View.GONE);
        binding.cardMartialArts.setVisibility(View.GONE);
    }

    private void showGamesPage() {
        binding.txtTitle.setVisibility(View.VISIBLE);
        binding.txtTitle.setText("Games");
        binding.welcomeName.setVisibility(View.GONE);
        binding.homeContent.setVisibility(View.GONE);
        binding.gamesContent.setVisibility(View.VISIBLE);
        binding.newsContent.setVisibility(View.GONE);
        hideSportsCards();
        buildGamesPage();
        binding.addGameButton.setVisibility(isAdmin() ? View.VISIBLE : View.GONE);
        binding.deleteGameButton.setVisibility(isAdmin() ? View.VISIBLE : View.GONE);
        binding.addNewsButton.setVisibility(isAdmin() ? View.VISIBLE : View.GONE);
        binding.deleteNewsButton.setVisibility(isAdmin() ? View.VISIBLE : View.GONE);
        binding.editNewsButton.setVisibility(isAdmin() ? View.VISIBLE : View.GONE);
        moveNewsControlsAboveContent();
    }

    private void buildGamesPage() {
        if (gamesBuilt) return; gamesBuilt = true;
        android.widget.LinearLayout content=binding.gamesContent; content.removeAllViews();
        TextView heading=new TextView(this); heading.setText("Games & Results"); heading.setTextSize(28); heading.setTextColor(0xFF17213D); heading.setTypeface(null, android.graphics.Typeface.BOLD); heading.setPadding(0,12,0,22); content.addView(heading);
        TextView tabs=new TextView(this); tabs.setText("University Games                         League Games"); tabs.setTextSize(17); tabs.setTextColor(0xFF17213D); tabs.setTypeface(null, android.graphics.Typeface.BOLD); tabs.setPadding(22,22,22,22); content.addView(tabs);
        TextView filters=new TextView(this); filters.setText("All Sports     Basketball     Football"); filters.setTextSize(16); filters.setTextColor(0xFFF5662B); filters.setPadding(10,18,10,18); content.addView(filters);
        addGameCard(content,"Men's Basketball","League Game","State Owls","84","Metro Hawks","78","WIN","Yesterday","Arena Hall A");
        addGameCard(content,"Men's Football","University Game","State Owls","VS","Coastal FC","","UPCOMING","Tomorrow • 3:00 PM","Field B");
        addGameCard(content,"Women's Volleyball","League Game","State Owls","1","Valley Bears","3","LOSS","Oct 14","State Arena");
        restoreCards(content,"games",3);
        if (isAdmin()) { moveGameControlsAboveContent(); }
    }

    private void addGameCard(android.widget.LinearLayout parent,String sport,String type,String home,String homeScore,String away,String awayScore,String status,String date,String venue){
        TextView card=new TextView(this); setGameText(card,sport,type,home,homeScore,away,awayScore,status,date,venue); card.setTextSize(17); card.setLineSpacing(3,1.0f); card.setTextColor(0xFF17213D); card.setPadding(24,22,18,22); android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable(); bg.setColor(0xFFFFFFFF); bg.setCornerRadius(24); bg.setStroke(1,0xFFE4E7EC); card.setBackground(bg); if(isAdmin()) card.setOnClickListener(v->editGameCard(card,sport,type,home,homeScore,away,awayScore,status,date,venue)); android.widget.LinearLayout.LayoutParams lp=new android.widget.LinearLayout.LayoutParams(-1,-2); lp.setMargins(0,16,0,0); parent.addView(card,lp);
    }

    private void setGameText(TextView card,String sport,String type,String home,String hs,String away,String as,String status,String date,String venue){String value=sport+"  •  "+type+"\n\n"+home+"   "+hs+"  -  "+as+"   "+away+"\n\n"+status+"\n\n"+date+"  •  "+venue;android.text.SpannableString styled=new android.text.SpannableString(value);int statusStart=value.indexOf(status);int sportStart=value.indexOf(sport);styled.setSpan(new android.text.style.ForegroundColorSpan(0xFFF5662B),sportStart,sportStart+sport.length(),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);styled.setSpan(new android.text.style.ForegroundColorSpan(status.equalsIgnoreCase("WIN")?0xFF42B883:status.equalsIgnoreCase("LOSS")?0xFFE05252:0xFFF5662B),statusStart,statusStart+status.length(),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);card.setText(styled);}
    private void moveGameControlsAboveContent(){View[] controls={binding.addGameButton,binding.deleteGameButton};for(View c:controls){if(c.getParent() instanceof android.view.ViewGroup)((android.view.ViewGroup)c.getParent()).removeView(c);binding.gamesContent.addView(c,Math.min(1,binding.gamesContent.getChildCount()));}}
    private void editGameCard(TextView card,String sport,String type,String home,String hs,String away,String as,String status,String date,String venue){LinearLayout f=new LinearLayout(this);f.setOrientation(LinearLayout.VERTICAL);EditText[] e={field("Sport"),field("Game type"),field("Home team"),field("Home score"),field("Away team"),field("Away score"),field("Status"),field("Date / time"),field("Venue")};String[] v={sport,type,home,hs,away,as,status,date,venue};for(int i=0;i<e.length;i++){e[i].setText(v[i]);f.addView(e[i]);}new AlertDialog.Builder(this).setTitle("Edit game").setView(f).setNegativeButton("Cancel",null).setPositiveButton("Save",(d,w)->{String[] n=new String[e.length];for(int i=0;i<e.length;i++)n[i]=e[i].getText().toString().trim();setGameText(card,n[0],n[1],n[2],n[3],n[4],n[5],n[6],n[7],n[8]);card.setOnClickListener(x->editGameCard(card,n[0],n[1],n[2],n[3],n[4],n[5],n[6],n[7],n[8]));}).show();}

    private void showNewsPage() {
        binding.txtTitle.setVisibility(View.VISIBLE);
        binding.txtTitle.setText("News");
        binding.welcomeName.setVisibility(View.GONE);
        binding.homeContent.setVisibility(View.GONE);
        binding.gamesContent.setVisibility(View.GONE);
        binding.newsContent.setVisibility(View.VISIBLE);
        hideSportsCards();
        buildAnnouncementsPage();
        binding.addGameButton.setVisibility(View.GONE);
        binding.deleteGameButton.setVisibility(View.GONE);
        binding.addNewsButton.setVisibility(View.GONE);
        binding.deleteNewsButton.setVisibility(View.GONE);
        binding.editNewsButton.setVisibility(View.GONE);
    }

    private void buildAnnouncementsPage() {
        if (announcementsBuilt) return;
        announcementsBuilt = true;
        android.widget.LinearLayout content = binding.newsContent;
        content.removeAllViews();
        TextView heading = new TextView(this); heading.setText("Announcements"); heading.setTextSize(28); heading.setTextColor(getColor(com.example.linearlayout2.R.color.gray_800)); heading.setTypeface(null, android.graphics.Typeface.BOLD); heading.setPadding(0, 12, 0, 18); content.addView(heading);
        EditText search = new EditText(this); search.setHint("⌕  Search announcements..."); search.setHintTextColor(0xFF737B8C); search.setTextColor(getColor(com.example.linearlayout2.R.color.gray_800)); search.setSingleLine(true); search.setTextSize(16); search.setBackgroundResource(com.example.linearlayout2.R.drawable.announcement_search_bg); content.addView(search, new android.widget.LinearLayout.LayoutParams(-1, 64));
        search.setOnEditorActionListener((v, actionId, event) -> false);
        search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int b,int c){} public void onTextChanged(CharSequence s,int a,int b,int c){String q=s.toString().toLowerCase().trim();for(int i=2;i<content.getChildCount();i++){View item=content.getChildAt(i);item.setVisibility(q.isEmpty()||(item instanceof TextView&&((TextView)item).getText().toString().toLowerCase().contains(q))?View.VISIBLE:View.GONE);}} public void afterTextChanged(android.text.Editable e){}});
        addAnnouncement(content, "RECRUITMENT", "Oct 15, 2024", "Varsity Basketball Tryouts Open", "Open tryouts for Men's and Women's basketball teams will commence next Wednesday. Registration is required in advance.");
        addAnnouncement(content, "SCHEDULE CHANGE", "Oct 12, 2024", "Home Game Venue Relocation", "Due to scheduled hall maintenance, all upcoming volleyball home matches for the weekend will be shifted to Arena Hall B.");
        addAnnouncement(content, "GENERAL", "Oct 10, 2024", "New Strength & Conditioning Coach", "The Athletic Department is thrilled to welcome Coach Alan Miller to lead our elite athlete conditioning programs.");
        restoreCards(content,"news",2);
    }

    private void addAnnouncement(android.widget.LinearLayout parent, String category, String date, String title, String details) {
        TextView card = new TextView(this); setAnnouncementText(card, category, date, title, details); card.setTextSize(16); card.setLineSpacing(3, 1.0f); card.setPadding(24, 22, 18, 22); android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable(); bg.setColor(0xFFFFFFFF); bg.setCornerRadius(24); bg.setStroke(1, 0xFFE4E7EC); card.setBackground(bg); if (isAdmin()) card.setOnClickListener(v -> editAnnouncement(card, category, date, title, details)); android.widget.LinearLayout.LayoutParams lp = new android.widget.LinearLayout.LayoutParams(-1, -2); lp.setMargins(0, 16, 0, 0); parent.addView(card, lp);
    }

    private void setAnnouncementText(TextView card, String category, String date, String title, String details) {
        String value = category + "                                      " + date + "\n\n" + title + "\n\n" + details + "\n\nRead Full Details                                      →";
        android.text.SpannableString styled = new android.text.SpannableString(value);
        int titleStart = value.indexOf(title); int detailsStart = value.indexOf(details, titleStart + title.length());
        styled.setSpan(new android.text.style.ForegroundColorSpan(0xFFF5662B), titleStart, titleStart + title.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        styled.setSpan(new android.text.style.ForegroundColorSpan(0xFF64748B), detailsStart, detailsStart + details.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        card.setText(styled); card.setTextColor(0xFF17213D);
    }

    private void editAnnouncement(TextView card, String category, String date, String oldTitle, String oldDetails) {
        LinearLayout form = new LinearLayout(this); form.setOrientation(LinearLayout.VERTICAL); form.setPadding(24, 0, 24, 0);
        EditText categoryInput = field("Category"); categoryInput.setText(category); EditText dateInput = field("Announcement date"); dateInput.setText(date); EditText title = field("News title"); title.setText(oldTitle); EditText details = field("News details"); details.setText(oldDetails); details.setMinLines(4); form.addView(categoryInput); form.addView(dateInput); form.addView(title); form.addView(details);
        new AlertDialog.Builder(this).setTitle("Edit announcement").setView(form).setNegativeButton("Cancel", null).setPositiveButton("Save", (d, w) -> { String newCategory=categoryInput.getText().toString().trim(); String newDate=dateInput.getText().toString().trim(); String newTitle=title.getText().toString().trim(); String newDetails=details.getText().toString().trim(); setAnnouncementText(card,newCategory,newDate,newTitle,newDetails); card.setOnClickListener(v -> editAnnouncement(card,newCategory,newDate,newTitle,newDetails)); }).show();
    }

    private void hideSportsCards() {
        binding.cardBasketball.setVisibility(View.GONE); binding.cardHockey.setVisibility(View.GONE);
        binding.cardFootball.setVisibility(View.GONE); binding.cardRugby.setVisibility(View.GONE);
        binding.cardSwimming.setVisibility(View.GONE); binding.cardMartialArts.setVisibility(View.GONE);
    }

    private boolean isAdmin() {
        return FirebaseAuth.getInstance().getCurrentUser() != null
                && "wenwahawi@gmail.com".equalsIgnoreCase(FirebaseAuth.getInstance().getCurrentUser().getEmail());
    }

    private void moveNewsControlsAboveContent() {
        View[] controls = {binding.addNewsButton, binding.editNewsButton, binding.deleteNewsButton};
        for (View control : controls) {
            if (control.getParent() instanceof android.view.ViewGroup) {
                ((android.view.ViewGroup) control.getParent()).removeView(control);
            }
            binding.newsContent.addView(control, Math.min(1, binding.newsContent.getChildCount()));
        }
    }

    private void editContent(String title, android.widget.LinearLayout target) {
        EditText input = new EditText(this); input.setHint("Enter title/details");
        new AlertDialog.Builder(this).setTitle(title).setView(input).setNegativeButton("Cancel", null).setPositiveButton("Save", (d, w) -> {
            if (input.getText().toString().trim().isEmpty()) return;
            TextView item = new TextView(this); item.setText(input.getText().toString().trim()); item.setTextColor(getColor(com.example.linearlayout2.R.color.onSurface)); item.setTextSize(15); item.setPadding(16, 20, 16, 20); target.addView(item); Toast.makeText(this, title + " saved", Toast.LENGTH_SHORT).show();
        }).show();
    }

    private void editGame() {
        LinearLayout form = new LinearLayout(this); form.setOrientation(LinearLayout.VERTICAL); form.setPadding(24, 0, 24, 0);
        EditText type = field("Game type (e.g. Basketball)"); EditText teams = field("Who vs who"); EditText time = field("Time"); EditText date = field("Date"); EditText venue = field("Venue");
        form.addView(type); form.addView(teams); form.addView(time); form.addView(date); form.addView(venue);
        new AlertDialog.Builder(this).setTitle("Edit upcoming game").setView(form).setNegativeButton("Cancel", null).setPositiveButton("Save", (d, w) -> {
            String details = type.getText().toString().trim() + "\n" + teams.getText().toString().trim() + "\n" + date.getText().toString().trim() + " • " + time.getText().toString().trim() + " • " + venue.getText().toString().trim();
            TextView item = new TextView(this); item.setText(details); item.setTextColor(getColor(com.example.linearlayout2.R.color.onSurface)); item.setTextSize(15); item.setPadding(16, 20, 16, 20); binding.gamesContent.addView(item); Toast.makeText(this, "Game saved", Toast.LENGTH_SHORT).show();
        }).show();
    }

    private void editNews() {
        LinearLayout form = new LinearLayout(this); form.setOrientation(LinearLayout.VERTICAL); form.setPadding(24, 0, 24, 0);
        EditText title = field("News title"); EditText details = field("News details"); details.setMinLines(4);
        form.addView(title); form.addView(details);
        new AlertDialog.Builder(this).setTitle("Edit news").setView(form).setNegativeButton("Cancel", null).setPositiveButton("Save", (d, w) -> {
            LinearLayout card = new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL); card.setPadding(16, 20, 16, 20);
            TextView heading = new TextView(this); heading.setText(title.getText().toString().trim()); heading.setTextColor(getColor(com.example.linearlayout2.R.color.onSurface)); heading.setTextSize(16); heading.setTypeface(null, android.graphics.Typeface.BOLD);
            TextView body = new TextView(this); body.setText(details.getText().toString().trim()); body.setTextColor(getColor(com.example.linearlayout2.R.color.onSurfaceVariant)); body.setTextSize(13);
            card.addView(heading); card.addView(body); card.setOnClickListener(v -> editNews()); binding.newsContent.addView(card); Toast.makeText(this, "News saved", Toast.LENGTH_SHORT).show();
        }).show();
    }

    private EditText field(String hint) {
        EditText input = new EditText(this);
        input.setHint(hint);
        input.setHintTextColor(0xFF999999);
        input.setTextColor(getColor(com.example.linearlayout2.R.color.gray_800));
        input.setPadding(0, 8, 0, 8);
        return input;
    }

    private void deleteContent(android.widget.LinearLayout target) {
        new AlertDialog.Builder(this).setTitle("Delete item?").setMessage("Remove the latest item from this tab?").setNegativeButton("Cancel", null).setPositiveButton("Delete", (d, w) -> { if (target.getChildCount() > 2) target.removeViewAt(target.getChildCount() - 1); else if (target.getChildCount() > 1) target.removeViewAt(1); Toast.makeText(this, "Item deleted", Toast.LENGTH_SHORT).show(); }).show();
    }

    private void buildFeaturedGames() {
        binding.featuredGamesContainer.removeAllViews();
        for (int index = 0; index < 3; index++) {
            if (getFeaturedGameActive(index)) {
                binding.featuredGamesContainer.addView(createFeaturedGameHero(index));
            }
        }
        if (isAdmin()) {
            Button addButton = new Button(this);
            addButton.setText("+ Add featured game");
            addButton.setAllCaps(false);
            addButton.setTextColor(getColor(com.example.linearlayout2.R.color.black));
            addButton.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                    getColor(com.example.linearlayout2.R.color.primary)));
            addButton.setOnClickListener(v -> addFeaturedGame());
            android.widget.LinearLayout.LayoutParams params = new android.widget.LinearLayout.LayoutParams(-1, -2);
            params.setMargins(0, 12, 0, 0);
            binding.featuredGamesContainer.addView(addButton, params);
        }
    }

    private android.view.View createFeaturedGameHero(int index) {
        androidx.cardview.widget.CardView card = new androidx.cardview.widget.CardView(this);
        card.setRadius(dp(18));
        card.setCardElevation(dp(3));
        card.setCardBackgroundColor(getColor(com.example.linearlayout2.R.color.surfaceVariant));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(18), dp(16), dp(18), dp(16));

        String[] game = getFeaturedGame(index);
        TextView label = heroText(game[0].toUpperCase(), 11, com.example.linearlayout2.R.color.primary, true);
        TextView teams = heroText(game[1], 19, com.example.linearlayout2.R.color.white, true);
        teams.setPadding(0, dp(7), 0, 0);
        TextView details = heroText(game[2], 13, com.example.linearlayout2.R.color.onSurfaceVariant, false);
        details.setPadding(0, dp(5), 0, 0);
        content.addView(label);
        content.addView(teams);
        content.addView(details);

        if (isAdmin()) {
            TextView manage = heroText("Edit or delete", 12, com.example.linearlayout2.R.color.usiu_yellow, true);
            manage.setGravity(android.view.Gravity.END);
            manage.setPadding(0, dp(10), 0, 0);
            content.addView(manage);
            card.setOnClickListener(v -> showFeaturedGameActions(index));
        }
        card.addView(content);
        android.widget.LinearLayout.LayoutParams params = new android.widget.LinearLayout.LayoutParams(-1, -2);
        params.setMargins(0, dp(10), 0, 0);
        card.setLayoutParams(params);
        return card;
    }

    private TextView heroText(String text, int sizeSp, int colorRes, boolean bold) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(sizeSp);
        view.setTextColor(getColor(colorRes));
        view.setTypeface(null, bold ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
        return view;
    }

    private void showFeaturedGameActions(int index) {
        new AlertDialog.Builder(this)
                .setTitle("Featured game")
                .setItems(new String[]{"Edit game", "Delete game"}, (dialog, selected) -> {
                    if (selected == 0) editFeaturedGame(index, false);
                    else new AlertDialog.Builder(this)
                            .setTitle("Delete featured game?")
                            .setMessage("This removes the game from the Home screen.")
                            .setNegativeButton("Cancel", null)
                            .setPositiveButton("Delete", (d, w) -> {
                                getSharedPreferences("featured_games", MODE_PRIVATE).edit()
                                        .putBoolean("active_" + index, false).apply();
                                buildFeaturedGames();
                            }).show();
                }).show();
    }

    private void addFeaturedGame() {
        for (int index = 0; index < 3; index++) {
            if (!getFeaturedGameActive(index)) {
                editFeaturedGame(index, true);
                return;
            }
        }
        Toast.makeText(this, "Delete a featured game before adding another", Toast.LENGTH_SHORT).show();
    }

    private void editFeaturedGame(int index, boolean isNew) {
        String[] game = getFeaturedGame(index);
        LinearLayout form = new LinearLayout(this);
        form.setPadding(dp(20), 0, dp(20), 0);
        form.setOrientation(LinearLayout.VERTICAL);
        EditText sport = field("Sport and competition");
        EditText teams = field("Teams");
        EditText details = field("Date, time and venue");
        sport.setText(game[0]);
        teams.setText(game[1]);
        details.setText(game[2]);
        form.addView(sport); form.addView(teams); form.addView(details);
        new AlertDialog.Builder(this).setTitle(isNew ? "Add featured game" : "Edit featured game")
                .setView(form).setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (dialog, which) -> {
                    getSharedPreferences("featured_games", MODE_PRIVATE).edit()
                            .putBoolean("active_" + index, true)
                            .putString("sport_" + index, sport.getText().toString().trim())
                            .putString("teams_" + index, teams.getText().toString().trim())
                            .putString("details_" + index, details.getText().toString().trim())
                            .apply();
                    buildFeaturedGames();
                }).show();
    }

    private String[] getFeaturedGame(int index) {
        String[][] defaults = {
                {"Men's Basketball · League Game", "USIU Tigers  vs  Metro Hawks", "25 Aug · 4:00 PM · Arena Hall"},
                {"Women's Volleyball · University Game", "USIU Tigers  vs  Coastal Queens", "27 Aug · 2:00 PM · Sports Complex"},
                {"Men's Football · League Game", "USIU Tigers  vs  Nairobi Stars", "30 Aug · 3:30 PM · Main Field"}
        };
        android.content.SharedPreferences prefs = getSharedPreferences("featured_games", MODE_PRIVATE);
        return new String[]{
                prefs.getString("sport_" + index, defaults[index][0]),
                prefs.getString("teams_" + index, defaults[index][1]),
                prefs.getString("details_" + index, defaults[index][2])
        };
    }

    private boolean getFeaturedGameActive(int index) {
        return getSharedPreferences("featured_games", MODE_PRIVATE).getBoolean("active_" + index, true);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void startGenderSelection(String sportName) {
        Intent intent = new Intent(this, GenderSelectionActivity.class);
        intent.putExtra("EXTRA_SPORT_NAME", sportName);
        startActivity(intent);
        overridePendingTransition(com.example.linearlayout2.R.anim.slide_in_right, com.example.linearlayout2.R.anim.slide_out_left);
    }
}
