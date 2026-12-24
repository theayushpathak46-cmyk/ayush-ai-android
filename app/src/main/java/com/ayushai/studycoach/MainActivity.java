package com.ayushai.studycoach;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.speech.tts.TextToSpeech;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    final int BG=Color.rgb(10,17,29), PANEL=Color.rgb(23,35,51), GREEN=Color.rgb(91,222,157), MUTED=Color.rgb(174,190,207);
    LinearLayout root, content, nav;
    TextToSpeech tts;
    CountDownTimer timer;
    long selected=25*60000L, left=selected;
    boolean running=false;
    int completed=0;
    String currentTab="Home", currentSubject="Mathematics Standard", currentChapter="";
    TextView timerDisplay;
    Map<String,List<String>> courses=new LinkedHashMap<>();

    int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    GradientDrawable bg(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(r));return d;}
    TextView text(String s,int z,int c){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(c);return t;}
    Button button(String s){Button b=new Button(this);b.setText(s);b.setAllCaps(false);return b;}
    void gap(LinearLayout p,int h){View v=new View(this);p.addView(v,new LinearLayout.LayoutParams(1,dp(h)));}
    LinearLayout panel(LinearLayout p){LinearLayout x=new LinearLayout(this);x.setOrientation(1);x.setPadding(dp(15),dp(13),dp(15),dp(13));x.setBackground(bg(PANEL,17));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(12);p.addView(x,lp);return x;}
    void heading(LinearLayout p,String s){TextView t=text(s,13,GREEN);t.setTypeface(null,Typeface.BOLD);p.addView(t);gap(p,7);}
    void initCourses(){
        courses.put("Mathematics Standard",Arrays.asList("Real Numbers","Polynomials","Pair of Linear Equations in Two Variables","Quadratic Equations","Arithmetic Progressions","Triangles","Coordinate Geometry","Introduction to Trigonometry","Some Applications of Trigonometry","Circles","Areas Related to Circles","Surface Areas and Volumes","Statistics","Probability"));
        courses.put("Science",Arrays.asList("Chemical Reactions and Equations","Acids, Bases and Salts","Metals and Non-metals","Carbon and its Compounds","Life Processes","Control and Coordination","How do Organisms Reproduce?","Heredity","Light – Reflection and Refraction","The Human Eye and the Colourful World","Electricity","Magnetic Effects of Electric Current","Our Environment"));
        courses.put("Social Science",Arrays.asList("The Rise of Nationalism in Europe","Nationalism in India","The Making of a Global World","The Age of Industrialisation","Print Culture and the Modern World","Resources and Development","Forest and Wildlife Resources","Water Resources","Agriculture","Minerals and Energy Resources","Manufacturing Industries","Lifelines of National Economy","Power Sharing","Federalism","Gender, Religion and Caste","Political Parties","Outcomes of Democracy","Development","Sectors of the Indian Economy","Money and Credit","Globalisation and the Indian Economy","Consumer Rights"));
        courses.put("English",Arrays.asList("A Letter to God","Nelson Mandela: Long Walk to Freedom","Two Stories about Flying","From the Diary of Anne Frank","Glimpses of India","Mijbil the Otter","Madam Rides the Bus","The Sermon at Benares","The Proposal","A Triumph of Surgery","The Thief's Story","The Midnight Visitor","A Question of Trust","Footprints Without Feet","The Making of a Scientist","The Necklace","Bholi","The Book That Saved the Earth"));
        courses.put("Hindi A",Arrays.asList("क्षितिज – सूरदास के पद","क्षितिज – राम-लक्ष्मण-परशुराम संवाद","क्षितिज – सवैया और कवित्त","क्षितिज – आत्मकथ्य","क्षितिज – उत्साह और अट नहीं रही","क्षितिज – यह दंतुरित मुस्कान और फसल","क्षितिज – छाया मत छूना","क्षितिज – कन्यादान","क्षितिज – संगतकार","क्षितिज – नेताजी का चश्मा","क्षितिज – बालगोबिन भगत","क्षितिज – लखनवी अंदाज़","क्षितिज – मानवीय करुणा की दिव्य चमक","क्षितिज – एक कहानी यह भी","क्षितिज – स्त्री शिक्षा के विरोधी कुतर्कों का खंडन","कृतिका – माता का आँचल","कृतिका – जॉर्ज पंचम की नाक","कृतिका – साना-साना हाथ जोड़ि","कृतिका – एही ठैयाँ झुलनी हेरानी हो रामा!","कृतिका – मैं क्यों लिखता हूँ"));
        courses.put("IT 402",Arrays.asList("Communication Skills-II","Self-Management Skills-II","ICT Skills-II","Entrepreneurial Skills-II","Green Skills-II","Digital Documentation (Advanced)","Electronic Spreadsheet (Advanced)","Database Management System","Maintain Healthy, Safe and Secure Working Environment"));
    }
    @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);completed=getPreferences(0).getInt("done",0);initCourses();tts=new TextToSpeech(this,new TextToSpeech.OnInitListener(){public void onInit(int s){if(s==TextToSpeech.SUCCESS)tts.setLanguage(new Locale("en","IN"));}});buildShell();showTab("Home");}
    void buildShell(){
        LinearLayout page=new LinearLayout(this);page.setOrientation(1);page.setBackgroundColor(BG);setContentView(page);
        ScrollView scroll=new ScrollView(this);content=new LinearLayout(this);content.setOrientation(1);content.setPadding(dp(17),dp(18),dp(17),dp(20));scroll.addView(content,new ScrollView.LayoutParams(-1,-2));page.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        nav=new LinearLayout(this);nav.setPadding(dp(4),dp(7),dp(4),dp(7));nav.setBackgroundColor(Color.rgb(15,25,39));page.addView(nav,new LinearLayout.LayoutParams(-1,dp(62)));
        String[] tabs={"Home","Classroom","Daily Plan","Progress","Papers"};
        for(final String s:tabs){Button b=button(s);b.setTextSize(10);b.setPadding(0,0,0,0);nav.addView(b,new LinearLayout.LayoutParams(0,-1,1));b.setOnClickListener(new View.OnClickListener(){public void onClick(View v){showTab(s);}});}
    }
    void showTab(String tab){currentTab=tab;content.removeAllViews();
        if(tab.equals("Home"))home(); else if(tab.equals("Classroom"))classroom(); else if(tab.equals("Daily Plan"))daily(); else if(tab.equals("Progress"))progress(); else papers();
    }
    void brand(){TextView t=text("AYUSH AI   •   CLASS 10 / BOARD 2027",12,GREEN);t.setTypeface(null,Typeface.BOLD);content.addView(t);gap(content,8);}
    void home(){
        brand();TextView h=text("Hello, Ayush 👋",27,Color.WHITE);h.setTypeface(null,1);content.addView(h);content.addView(text("Your simple study space. One step at a time.",14,MUTED));gap(content,17);
        LinearLayout c=panel(content);heading(c,"CONTINUE LEARNING");c.addView(text("Mathematics – Standard (041)",20,Color.WHITE));c.addView(text("Choose a chapter in Classroom to continue.",13,MUTED));Button go=button("Open Classroom");c.addView(go);go.setOnClickListener(new View.OnClickListener(){public void onClick(View v){showTab("Classroom");}});
        LinearLayout grid=panel(content);heading(grid,"YOUR STUDY TOOLS");String[][] tools={{"📚  Chapter Classroom","Lessons, summaries and practice"},{"🗓  Daily Study Plan","What to study and how"},{"📈  Progress Report","Track completed chapters"},{"📝  Sample Papers","Practice and check answers"}};
        for(String[] item:tools){TextView row=text(item[0]+"\n"+item[1],16,Color.WHITE);row.setPadding(0,dp(8),0,dp(8));grid.addView(row);}
        LinearLayout ai=panel(content);heading(ai,"VOICE COACH");ai.addView(text("Select a chapter and tap “Read lesson aloud” to hear the lesson text.",14,Color.WHITE));Button speak=button("Speak study motivation");ai.addView(speak);speak.setOnClickListener(new View.OnClickListener(){public void onClick(View v){if(tts!=null)tts.speak("You can do this, Ayush. Focus on one small task at a time. Start your study session now.",TextToSpeech.QUEUE_FLUSH,null,"home");}});
    }
    void classroom(){
        brand();content.addView(text("Chapter Classroom",25,Color.WHITE));content.addView(text("Choose a subject, then open a chapter.",13,MUTED));gap(content,12);
        Spinner subject=new Spinner(this);String[] names=courses.keySet().toArray(new String[0]);subject.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,names));content.addView(subject);
        LinearLayout list=panel(content);final Spinner[] chapter={new Spinner(this)};list.addView(chapter[0]);
        TextView lesson=text("Select a chapter to see its classroom.",14,Color.WHITE);list.addView(lesson);gap(list,8);
        TextView detail=text("Lesson format: concept explanation → short summary → key terms/formulas → solved examples → important questions → MCQ practice → PYQ practice.",13,MUTED);list.addView(detail);
        Button read=button("Read lesson aloud");list.addView(read);read.setOnClickListener(new View.OnClickListener(){public void onClick(View v){if(tts!=null)tts.speak(lesson.getText()+" "+detail.getText(),TextToSpeech.QUEUE_FLUSH,null,"lesson");}});
        subject.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onNothingSelected(AdapterView<?> a){}public void onItemSelected(AdapterView<?> a,View v,int pos,long id){currentSubject=names[pos];List<String> arr=courses.get(currentSubject);chapter[0].setAdapter(new ArrayAdapter<>(MainActivity.this,android.R.layout.simple_spinner_dropdown_item,arr));chapter[0].setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onNothingSelected(android.widget.AdapterView<?> a){}public void onItemSelected(android.widget.AdapterView<?> a,View v,int p,long i){currentChapter=arr.get(p);lesson.setText(currentChapter);detail.setText("Study this chapter in this order:\n1. Watch/read the concept lesson.\n2. Learn the short summary and definitions.\n3. Practise NCERT examples and exercises.\n4. Attempt important and competency-based questions.\n5. Solve PYQs and review mistakes.\n\nFull verified lecture notes, chapter-specific question banks and PYQ solutions are content modules to be added; this starter screen does not contain all those materials yet.");}});}});
    }
    void daily(){
        brand();content.addView(text("Daily Study Plan",25,Color.WHITE));content.addView(text("A simple routine. Adjust the times to your tuition and rest.",13,MUTED));gap(content,12);
        String[][] rows={{"5:30–7:00","Mathematics Standard","Concept + NCERT problems"},{"7:30–9:00","Science","Read + diagrams + questions"},{"9:30–11:00","Social Science","One chapter + written answers"},{"11:00–12:00","English","Literature / grammar / writing"},{"1:00–2:00","Hindi A","क्षितिज / कृतिका / व्याकरण"},{"2:00–3:00","IT 402","Theory + practical concepts"},{"5:30–6:30","Question Bank","Mixed subject practice"},{"8:45–9:15","Revision","Recall today's learning"}};
        for(String[] r:rows){LinearLayout c=panel(content);c.addView(text(r[0]+"  •  "+r[1],16,Color.WHITE));c.addView(text(r[2],13,MUTED));}
        content.addView(text("Study in focused blocks, take short breaks, and protect your sleep.",12,GREEN));
    }
    void progress(){
        brand();content.addView(text("Progress Report",25,Color.WHITE));gap(content,10);
        LinearLayout c=panel(content);c.addView(text("Completed study sessions",14,MUTED));c.addView(text(""+completed,36,GREEN));Button plus=button("Mark one session complete");c.addView(plus);plus.setOnClickListener(new View.OnClickListener(){public void onClick(View v){completed++;getPreferences(0).edit().putInt("done",completed).apply();showTab("Progress");}});
        for(String s:courses.keySet()){LinearLayout p=panel(content);p.addView(text(s,17,Color.WHITE));p.addView(text(courses.get(s).size()+" chapter entries in starter index",12,MUTED));}
        content.addView(text("Chapter-level completion, test scores and weak-topic analytics can be added when the full lesson/question bank is connected.",12,MUTED));
    }
    void papers(){
        brand();content.addView(text("Sample Paper Centre",25,Color.WHITE));content.addView(text("Practice papers and marking schemes",13,MUTED));gap(content,10);
        String[] ss={"Mathematics Standard","Science","Social Science","English Language & Literature","Hindi A"};
        for(final String s:ss){LinearLayout c=panel(content);c.addView(text(s,17,Color.WHITE));c.addView(text("Official CBSE sample paper + marking scheme",12,MUTED));Button open=button("Open official CBSE papers");c.addView(open);open.setOnClickListener(new View.OnClickListener(){public void onClick(View v){startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://cbseacademic.nic.in/sqp_classx_2026-27.html")));}});}
        content.addView(text("AYUSH AI will host its own practice sets and answer explanations in a later content update.",12,MUTED));
    }
    @Override protected void onDestroy(){if(timer!=null)timer.cancel();if(tts!=null)tts.shutdown();super.onDestroy();}
}
