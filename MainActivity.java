package com.voidgo.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {
    private final int bg = Color.rgb(9, 11, 20);
    private final int panel = Color.rgb(20, 24, 40);
    private final int accent = Color.rgb(167, 139, 250);
    private final int white = Color.rgb(245, 245, 250);
    private final int muted = Color.rgb(170, 177, 198);
    private SharedPreferences prefs;
    private TextView positionText;
    private TextView favoritesText;
    private double demoLat = -23.5505, demoLon = -46.6333;
    private final ArrayList<String> favorites = new ArrayList<>();

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("voidgo", MODE_PRIVATE);
        demoLat = Double.longBitsToDouble(prefs.getLong("lat", Double.doubleToLongBits(demoLat)));
        demoLon = Double.longBitsToDouble(prefs.getLong("lon", Double.doubleToLongBits(demoLon)));
        buildUi();
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius); return d;
    }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setGravity(Gravity.CENTER_VERTICAL); return t;
    }
    private LinearLayout column() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l; }
    private LinearLayout row() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.HORIZONTAL); l.setGravity(Gravity.CENTER_VERTICAL); return l; }
    private void pad(View v, int p) { v.setPadding(p,p,p,p); }
    private LinearLayout.LayoutParams lp(int w, int h) { return new LinearLayout.LayoutParams(w,h); }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this); scroll.setBackgroundColor(bg);
        LinearLayout root = column(); pad(root, 20); root.setBackgroundColor(bg);
        TextView brand = text("VOIDGO", 30, white, true); root.addView(brand);
        TextView sub = text("PAINEL DE ACESSIBILIDADE • VERSÃO 0.1", 11, accent, true); root.addView(sub);
        TextView note = text("Aplicativo independente de demonstração. Não modifica nem controla Pokémon GO.", 13, muted, false);
        note.setPadding(0,12,0,16); root.addView(note);

        LinearLayout map = column(); pad(map,18); map.setBackground(shape(panel,24));
        map.addView(text("MAPA DE DEMONSTRAÇÃO", 13, accent, true));
        TextView mapInfo = text("Área de teste — use os controles abaixo para mover o marcador virtual.", 14, white, false);
        mapInfo.setPadding(0,10,0,10); map.addView(mapInfo);
        positionText = text("Posição de demonstração\n" + coords(), 15, white, true); map.addView(positionText);
        LinearLayout.LayoutParams mapLp = lp(-1,-2); mapLp.bottomMargin=16; root.addView(map,mapLp);

        addSection(root,"CONTROLES DE MOVIMENTO");
        LinearLayout padBox = column(); pad(padBox,14); padBox.setBackground(shape(panel,24));
        addMoveButton(padBox,"▲",0,-0.0005);
        LinearLayout middle = row(); middle.setGravity(Gravity.CENTER);
        addMoveButtonToRow(middle,"◀",-0.0005,0); addMoveButtonToRow(middle,"●",0,0); addMoveButtonToRow(middle,"▶",0.0005,0);
        padBox.addView(middle); addMoveButton(padBox,"▼",0,0.0005);
        TextView disclaimer = text("O joystick movimenta somente o marcador dentro desta demonstração.",12,muted,false); disclaimer.setPadding(0,10,0,0); padBox.addView(disclaimer);
        LinearLayout.LayoutParams pblp=lp(-1,-2); pblp.bottomMargin=16; root.addView(padBox,pblp);

        addSection(root,"FERRAMENTAS");
        LinearLayout tools = column(); pad(tools,16); tools.setBackground(shape(panel,24));
        addToggle(tools,"Pular animações do VoidGO","skip_anim",true);
        addToggle(tools,"Botões grandes","large_buttons",true);
        addToggle(tools,"Vibração nos controles","vibration",false);
        addToggle(tools,"Confirmação antes de limpar favoritos","confirm_clear",true);
        LinearLayout.LayoutParams tlp=lp(-1,-2); tlp.bottomMargin=16; root.addView(tools,tlp);

        addSection(root,"LOCAIS FAVORITOS");
        LinearLayout fav = column(); pad(fav,16); fav.setBackground(shape(panel,24));
        Button save = button("☆  Salvar posição de demonstração"); save.setOnClickListener(v -> { favorites.add(coords()); updateFavorites(); Toast.makeText(this,"Posição salva neste aparelho",Toast.LENGTH_SHORT).show(); }); fav.addView(save);
        favoritesText = text("Nenhum favorito salvo.",14,muted,false); favoritesText.setPadding(0,12,0,8); fav.addView(favoritesText);
        Button clear = button("Limpar favoritos"); clear.setOnClickListener(v -> { favorites.clear(); updateFavorites(); }); fav.addView(clear);
        LinearLayout.LayoutParams flp=lp(-1,-2); flp.bottomMargin=16; root.addView(fav,flp);

        TextView footer = text("VOIDGO • Projeto inicial\nRecursos de localização real, integração com jogos e GPS simulado não estão incluídos nesta versão.",12,muted,false); footer.setPadding(4,8,4,24); root.addView(footer);
        scroll.addView(root); setContentView(scroll);
    }
    private String coords(){ return String.format(Locale.US,"%.5f, %.5f",demoLat,demoLon); }
    private void addSection(LinearLayout root,String title){ TextView t=text(title,12,accent,true); t.setPadding(2,4,2,10); root.addView(t); }
    private Button button(String label){ Button b=new Button(this); b.setText(label); b.setTextColor(white); b.setAllCaps(false); b.setTextSize(14); b.setBackground(shape(Color.rgb(48,42,78),18)); return b; }
    private void addMoveButton(LinearLayout parent,String label,double dx,double dy){ Button b=button(label); b.setTextSize(20); LinearLayout.LayoutParams p=lp(-1,52); p.gravity=Gravity.CENTER; p.leftMargin=48; p.rightMargin=48; p.bottomMargin=5; parent.addView(b,p); b.setOnClickListener(v->move(dx,dy)); }
    private void addMoveButtonToRow(LinearLayout parent,String label,double dx,double dy){ Button b=button(label); b.setTextSize(18); LinearLayout.LayoutParams p=lp(68,54); p.setMargins(5,4,5,4); parent.addView(b,p); b.setOnClickListener(v->move(dx,dy)); }
    private void move(double dx,double dy){ demoLat+=dy; demoLon+=dx; positionText.setText("Posição de demonstração\n"+coords()); prefs.edit().putLong("lat",Double.doubleToLongBits(demoLat)).putLong("lon",Double.doubleToLongBits(demoLon)).apply(); }
    private void addToggle(LinearLayout parent,String label,String key,boolean def){ Switch s=new Switch(this); s.setText(label); s.setTextColor(white); s.setTextSize(14); s.setPadding(0,8,0,8); s.setChecked(prefs.getBoolean(key,def)); s.setOnCheckedChangeListener((button,checked)->prefs.edit().putBoolean(key,checked).apply()); parent.addView(s); }
    private void updateFavorites(){ if(favorites.isEmpty()){favoritesText.setText("Nenhum favorito salvo.");return;} StringBuilder b=new StringBuilder(); for(int i=0;i<favorites.size();i++) b.append(i+1).append(". ").append(favorites.get(i)).append("\n"); favoritesText.setText(b.toString()); }
}
