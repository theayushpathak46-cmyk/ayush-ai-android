package com.ayushai.studycoach;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.speech.tts.TextToSpeech;
import android.text.InputType;
import android.util.Base64;
import android.view.*;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    int BG=Color.rgb(10,17,29), PANEL=Color.rgb(23,35,51), GREEN=Color.rgb(91,222,157), MUTED=Color.rgb(174,190,207);
    LinearLayout root, content, nav;
    TextToSpeech tts;
    CountDownTimer timer;
    long selected=25*60000L, left=selected;
    boolean running=false;
    int completed=0;
    String currentTab="Home", currentSubject="Mathematics Standard", currentChapter="";
    TextView timerDisplay;
    Map<String,List<String>> courses=new LinkedHashMap<>();
    final ArrayList<ChatMessage> chatHistory=new ArrayList<>();
    final ExecutorService networkExecutor=Executors.newSingleThreadExecutor();
    LinearLayout chatMessages;
    TextView chatStatus;
    EditText chatInput;
    EditText imagePrompt;
    Button sendButton;
    EditText videoTopic;
    TextView videoScript;
    boolean darkMode=true, soundEnabled=true, welcomeVisible=true;
    TextView welcomeResult;
    String selectedProvider="Gemini", pendingImageData="", pendingImageMime="image/jpeg";
    static final int PICK_IMAGE=104;
    static final int NOTIFICATION_PERMISSION_REQUEST=105;

    static class ChatMessage {
        final String role;
        final String text;
        final String imageData;
        final String imageMime;
        ChatMessage(String role,String text){this(role,text,"","image/jpeg");}
        ChatMessage(String role,String text,String imageData,String imageMime){this.role=role;this.text=text;this.imageData=imageData;this.imageMime=imageMime;}
    }

    int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    GradientDrawable bg(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(r));return d;}
    TextView text(String s,int z,int c){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);if(!darkMode&&c==Color.WHITE)c=Color.rgb(24,35,47);t.setTextColor(c);return t;}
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
        courses.put("Hindi B",Arrays.asList("स्पर्श – साखी","स्पर्श – पद","स्पर्श – दोहे","स्पर्श – मनुष्यता","स्पर्श – पर्वत प्रदेश में पावस","स्पर्श – मधुर-मधुर मेरे दीपक जल","स्पर्श – तोप","स्पर्श – कर चले हम फ़िदा","स्पर्श – आत्मत्राण","संचयन – हरिहर काका","संचयन – सपनों के-से दिन","संचयन – टोपी शुक्ला"));
        courses.put("IT 402",Arrays.asList("Communication Skills-II","Self-Management Skills-II","ICT Skills-II","Entrepreneurial Skills-II","Green Skills-II","Digital Documentation (Advanced)","Electronic Spreadsheet (Advanced)","Database Management System","Maintain Healthy, Safe and Secure Working Environment"));
    }
    @Override public void onCreate(Bundle b){super.onCreate(b);darkMode=getPreferences(0).getBoolean("dark_mode",true);soundEnabled=getPreferences(0).getBoolean("sound_enabled",true);applyTheme();getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);completed=getPreferences(0).getInt("done",0);initCourses();tts=new TextToSpeech(this,new TextToSpeech.OnInitListener(){public void onInit(int s){if(s==TextToSpeech.SUCCESS){tts.setLanguage(new Locale("en","IN"));if(soundEnabled&&welcomeVisible)tts.speak("Hi, I am Ayush Pathak. My best friend is Munni. Are you Munni?",TextToSpeech.QUEUE_FLUSH,null,"welcome");}}});showWelcome();}
    void applyTheme(){
        if(darkMode){BG=Color.rgb(10,17,29);PANEL=Color.rgb(23,35,51);GREEN=Color.rgb(91,222,157);MUTED=Color.rgb(174,190,207);}
        else{BG=Color.rgb(244,248,250);PANEL=Color.WHITE;GREEN=Color.rgb(0,132,89);MUTED=Color.rgb(76,92,108);}
    }
    void showWelcome(){
        welcomeVisible=true;
        LinearLayout screen=new LinearLayout(this);screen.setOrientation(1);screen.setGravity(Gravity.CENTER);screen.setPadding(dp(26),dp(24),dp(26),dp(24));screen.setBackgroundColor(BG);
        TextView title=text("Welcome by Ayush Pathak",25,Color.WHITE);title.setTypeface(null,Typeface.BOLD);screen.addView(title);
        gap(screen,14);
        TextView greeting=text("Hi! I am Ayush Pathak.\nMy best friend is Munni.\nAre you Munni?",20,Color.WHITE);greeting.setGravity(Gravity.CENTER);screen.addView(greeting);
        welcomeResult=text("",24,GREEN);welcomeResult.setGravity(Gravity.CENTER);screen.addView(welcomeResult,new LinearLayout.LayoutParams(-1,dp(76)));
        LinearLayout answers=new LinearLayout(this);answers.setGravity(Gravity.CENTER);Button yes=button("Yes");Button no=button("No");answers.addView(yes);answers.addView(no);screen.addView(answers);
        Button start=button("Start");start.setTextSize(19);start.setTextColor(Color.WHITE);start.setBackground(bg(Color.rgb(45,177,113),28));start.setVisibility(View.GONE);
        LinearLayout.LayoutParams startParams=new LinearLayout.LayoutParams(-1,dp(58));startParams.topMargin=dp(18);screen.addView(start,startParams);
        yes.setOnClickListener(v->{welcomeResult.setText("Yes! Here is your toffee 🍬");start.setVisibility(View.VISIBLE);});
        no.setOnClickListener(v->{welcomeResult.setText("No? Here is a slipper 🩴");start.setVisibility(View.VISIBLE);});
        start.setOnClickListener(v->{welcomeVisible=false;buildShell();showTab("Home");});
        setContentView(screen);
    }
    void buildShell(){
        LinearLayout page=new LinearLayout(this);root=page;page.setOrientation(1);page.setBackgroundColor(BG);setContentView(page);
        ScrollView scroll=new ScrollView(this);content=new LinearLayout(this);content.setOrientation(1);content.setPadding(dp(17),dp(18),dp(17),dp(20));scroll.addView(content,new ScrollView.LayoutParams(-1,-2));page.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        nav=new LinearLayout(this);nav.setPadding(dp(4),dp(7),dp(4),dp(7));nav.setBackgroundColor(Color.rgb(15,25,39));page.addView(nav,new LinearLayout.LayoutParams(-1,dp(62)));
        String[] tabs={"Home","PYQ","Papers","AI Video","Books"};
        for(final String s:tabs){Button b=button(s.equals("Papers")?"Sample Paper":s);b.setTextSize(9);b.setPadding(0,0,0,0);nav.addView(b,new LinearLayout.LayoutParams(0,-1,1));b.setOnClickListener(new View.OnClickListener(){public void onClick(View v){showTab(s);}});}
    }
    void showTab(String tab){currentTab=tab;content.removeAllViews();
        if(tab.equals("Home"))home(); else if(tab.equals("PYQ"))pyq(); else if(tab.equals("Papers"))papers(); else if(tab.equals("AI Video"))aiVideos(); else if(tab.equals("Books"))books();
    }
    void brand(){
        LinearLayout header=new LinearLayout(this);header.setOrientation(0);header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title=text("AYUSH PATHAK AI",15,GREEN);title.setTypeface(null,Typeface.BOLD);
        header.addView(title,new LinearLayout.LayoutParams(0,-2,1));
        Button more=button("⋮");more.setTextSize(24);more.setPadding(dp(8),0,dp(8),0);header.addView(more);
        content.addView(header);
        more.setOnClickListener(v->{
            String[] items={"Settings","Dark mode: "+(darkMode?"On":"Off"),"Sound: "+(soundEnabled?"On":"Off"),"Help Center","Contact Ayush Pathak"};
            new AlertDialog.Builder(this).setTitle("Menu").setItems(items,(dialog,which)->{
                if(which==0)settingsScreen();
                else if(which==1)toggleDarkMode();
                else if(which==2)toggleSound();
                else if(which==3)helpScreen();
                else contactAyush();
            }).show();
        });
        gap(content,6);
    }
    void toggleDarkMode(){
        darkMode=!darkMode;getPreferences(0).edit().putBoolean("dark_mode",darkMode).apply();applyTheme();
        getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
        if(root!=null)root.setBackgroundColor(BG);
        showTab(currentTab);
    }
    void toggleSound(){
        soundEnabled=!soundEnabled;getPreferences(0).edit().putBoolean("sound_enabled",soundEnabled).apply();
        if(!soundEnabled&&tts!=null)tts.stop();
        Toast.makeText(this,"Sound "+(soundEnabled?"on":"off"),Toast.LENGTH_SHORT).show();
    }
    void settingsScreen(){
        content.removeAllViews();brand();content.addView(text("Settings",26,Color.WHITE));
        Button theme=button("Switch to "+(darkMode?"light":"dark")+" mode");content.addView(theme);theme.setOnClickListener(v->toggleDarkMode());
        Button sound=button("Sound: "+(soundEnabled?"On":"Off"));content.addView(sound);sound.setOnClickListener(v->toggleSound());
        boolean reminders=getPreferences(0).getBoolean("hourly_reminders",false);
        Button reminder=button("Hourly shayari notifications: "+(reminders?"On":"Off"));content.addView(reminder);
        reminder.setOnClickListener(v->setHourlyReminders(!getPreferences(0).getBoolean("hourly_reminders",false)));
        Button keys=button("Manage AI provider API keys");content.addView(keys);keys.setOnClickListener(v->apiSettings());
        Button help=button("Help Center");content.addView(help);help.setOnClickListener(v->helpScreen());
        Button back=button("Back to app");content.addView(back);back.setOnClickListener(v->showTab(currentTab));
    }
    void helpScreen(){
        content.removeAllViews();brand();content.addView(text("Help Center",26,Color.WHITE));
        content.addView(text("For app help, questions or feedback, contact Ayush Pathak.",15,MUTED));
        Button contact=button("Email Ayush Pathak");content.addView(contact);contact.setOnClickListener(v->contactAyush());
        content.addView(text("Email: theayushpathak46@gmail.com\n\nAI provider keys are yours. Keep them private; providers may charge for usage.",14,Color.WHITE));
        Button back=button("Back to app");content.addView(back);back.setOnClickListener(v->showTab(currentTab));
    }
    void contactAyush(){
        Intent email=new Intent(Intent.ACTION_SENDTO,android.net.Uri.parse("mailto:theayushpathak46@gmail.com"));
        startActivity(Intent.createChooser(email,"Email Ayush Pathak"));
    }
    void setHourlyReminders(boolean enabled){
        if(enabled&&Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=PackageManager.PERMISSION_GRANTED){
            getPreferences(0).edit().putBoolean("hourly_reminders",true).apply();
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},NOTIFICATION_PERMISSION_REQUEST);
            return;
        }
        getPreferences(0).edit().putBoolean("hourly_reminders",enabled).apply();
        if(enabled)HourlyMotivationReceiver.schedule(this);else HourlyMotivationReceiver.cancel(this);
        settingsScreen();
    }
    @Override public void onRequestPermissionsResult(int requestCode,String[] permissions,int[] grantResults){
        super.onRequestPermissionsResult(requestCode,permissions,grantResults);
        if(requestCode==NOTIFICATION_PERMISSION_REQUEST){
            boolean granted=grantResults.length>0&&grantResults[0]==PackageManager.PERMISSION_GRANTED;
            if(granted)HourlyMotivationReceiver.schedule(this);
            else getPreferences(0).edit().putBoolean("hourly_reminders",false).apply();
            settingsScreen();
        }
    }
    void home(){
        brand();TextView h=text("Hello, Ayush 👋",27,Color.WHITE);h.setTypeface(null,1);content.addView(h);content.addView(text("Class 10 • Board 2027 • Study dashboard",14,MUTED));gap(content,12);
        LinearLayout subjectCard=panel(content);heading(subjectCard,"CHOOSE SUBJECT & CHAPTER");
        Spinner subject=new Spinner(this);String[] names=courses.keySet().toArray(new String[0]);subject.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,names));subjectCard.addView(subject);
        Spinner chapter=new Spinner(this);subjectCard.addView(chapter);
        subject.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onNothingSelected(AdapterView<?> a){}public void onItemSelected(AdapterView<?> a,View v,int pos,long id){
            currentSubject=names[pos];List<String> chapters=courses.get(currentSubject);
            chapter.setAdapter(new ArrayAdapter<>(MainActivity.this,android.R.layout.simple_spinner_dropdown_item,chapters));
            chapter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onNothingSelected(AdapterView<?> x){}public void onItemSelected(AdapterView<?> x,View y,int index,long itemId){currentChapter=chapters.get(index);}});
        }});
        LinearLayout plan=panel(content);heading(plan,"TODAY'S PLAN • FROM 1 JAN 2027");
        plan.addView(text(todayPlan(),15,Color.WHITE));
        plan.addView(text("Rotates through every indexed Class 10 subject and chapter. Update study time around school and tuition.",12,MUTED));
        LinearLayout actions=panel(content);heading(actions,"FOCUS & EXAM TOOLS");
        TextView clock=text("25:00 focus session",18,Color.WHITE);actions.addView(clock);
        Button focus=button("Start Focus Mode");actions.addView(focus);focus.setOnClickListener(v->startFocusMode());
        Button timetable=button("Official CBSE 2027 date sheet");actions.addView(timetable);
        timetable.setOnClickListener(v->openUrl("https://www.cbse.gov.in/cbsenew/examination.html"));
        LinearLayout ai=panel(content);heading(ai,"AI STUDY ASSISTANT");
        ai.addView(text("Chat with Gemini, ChatGPT or Claude. Solve question photos and generate study images.",14,Color.WHITE));
        Button ask=button("Open AI chat & settings");ai.addView(ask);ask.setOnClickListener(v->aiTutor());
        Button pyqButton=button("Find PYQs for "+currentSubject);ai.addView(pyqButton);pyqButton.setOnClickListener(v->showTab("PYQ"));
        Button paperButton=button("Open sample papers + solutions");ai.addView(paperButton);paperButton.setOnClickListener(v->showTab("Papers"));
        Button important=button("Generate important questions for "+currentChapter);ai.addView(important);
        important.setOnClickListener(v->{aiTutor();if(chatInput!=null)chatInput.setText("Create important CBSE Class 10 exam questions with answers for "+currentSubject+", chapter "+currentChapter+". Label them as AI practice, not official predictions.");});
    }
    String todayPlan(){
        Calendar start=Calendar.getInstance();start.clear();start.set(2027,Calendar.JANUARY,1);
        Calendar today=Calendar.getInstance();today.set(Calendar.HOUR_OF_DAY,0);today.set(Calendar.MINUTE,0);today.set(Calendar.SECOND,0);today.set(Calendar.MILLISECOND,0);
        long day=Math.max(0,(today.getTimeInMillis()-start.getTimeInMillis())/86400000L);
        String[] subjects=courses.keySet().toArray(new String[0]);
        int first=(int)(day%subjects.length),second=(first+3)%subjects.length;
        String a=subjects[first],b=subjects[second];
        List<String> ca=courses.get(a),cb=courses.get(b);
        String chapterA=ca.get((int)((day/subjects.length)%ca.size()));
        String chapterB=cb.get((int)((day/subjects.length)%cb.size()));
        Calendar planned=(Calendar)start.clone();planned.add(Calendar.DAY_OF_YEAR,(int)day);
        String date=new java.text.SimpleDateFormat("EEE, d MMM",Locale.getDefault()).format(planned.getTime());
        return date+"\n1. "+a+" — "+chapterA+" (60 min: concept + NCERT)\n2. "+b+" — "+chapterB+" (45 min: practice + recall)\n3. 20 min: revise yesterday's mistakes";
    }
    void startFocusMode(){
        final Dialog dialog=new Dialog(this);
        LinearLayout screen=new LinearLayout(this);screen.setGravity(Gravity.CENTER);screen.setOrientation(1);screen.setPadding(dp(28),dp(24),dp(28),dp(24));screen.setBackgroundColor(BG);
        TextView title=text("FOCUS MODE",16,GREEN);title.setTypeface(null,Typeface.BOLD);screen.addView(title);
        timerDisplay=text(String.format(Locale.getDefault(),"%02d:%02d",left/60000,(left%60000)/1000),58,Color.WHITE);screen.addView(timerDisplay);
        screen.addView(text("One task. One focused session.",15,MUTED));gap(screen,20);
        Button pause=button("Start 25-minute focus");screen.addView(pause);
        Button finish=button("End focus session");screen.addView(finish);
        pause.setOnClickListener(v->{
            if(running){if(timer!=null)timer.cancel();running=false;pause.setText("Resume focus");}
            else{
                if(left<=0)left=selected;
                running=true;pause.setText("Pause");
                timer=new CountDownTimer(left,1000){
                    public void onTick(long millis){left=millis;timerDisplay.setText(String.format(Locale.getDefault(),"%02d:%02d",millis/60000,(millis%60000)/1000));}
                    public void onFinish(){left=0;running=false;completed++;getPreferences(0).edit().putInt("done",completed).apply();timerDisplay.setText("Done!");pause.setText("Start another session");}
                }.start();
            }
        });
        finish.setOnClickListener(v->{if(timer!=null)timer.cancel();running=false;left=selected;dialog.dismiss();getWindow().getDecorView().setSystemUiVisibility(0);});
        dialog.setContentView(screen);dialog.setCancelable(false);
        Window window=dialog.getWindow();if(window!=null){window.setBackgroundDrawableResource(android.R.color.transparent);window.setLayout(-1,-1);}
        dialog.show();if(dialog.getWindow()!=null)dialog.getWindow().setLayout(-1,-1);
        screen.setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
    }
    void classroom(){
        brand();content.addView(text("Chapter Classroom",25,Color.WHITE));content.addView(text("Choose a subject, then open a chapter.",13,MUTED));gap(content,12);
        Spinner subject=new Spinner(this);String[] names=courses.keySet().toArray(new String[0]);subject.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,names));subject.setSelection(Math.max(0,Arrays.asList(names).indexOf(currentSubject)));content.addView(subject);
        LinearLayout list=panel(content);final Spinner[] chapter={new Spinner(this)};list.addView(chapter[0]);
        TextView lesson=text("Select a chapter to see its classroom.",14,Color.WHITE);list.addView(lesson);gap(list,8);
        TextView detail=text("Lesson format: concept explanation → short summary → key terms/formulas → solved examples → important questions → MCQ practice → PYQ practice.",13,MUTED);list.addView(detail);
        Button read=button("Read lesson aloud");list.addView(read);read.setOnClickListener(new View.OnClickListener(){public void onClick(View v){if(tts!=null)tts.speak(lesson.getText()+" "+detail.getText(),TextToSpeech.QUEUE_FLUSH,null,"lesson");}});
        subject.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onNothingSelected(AdapterView<?> a){}public void onItemSelected(AdapterView<?> a,View v,int pos,long id){currentSubject=names[pos];List<String> arr=courses.get(currentSubject);chapter[0].setAdapter(new ArrayAdapter<>(MainActivity.this,android.R.layout.simple_spinner_dropdown_item,arr));chapter[0].setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onNothingSelected(android.widget.AdapterView<?> a){}public void onItemSelected(android.widget.AdapterView<?> a,View v,int p,long i){currentChapter=arr.get(p);lesson.setText(currentChapter);detail.setText("Study this chapter in this order:\n1. Watch/read the concept lesson.\n2. Learn the short summary and definitions.\n3. Practise NCERT examples and exercises.\n4. Attempt important and competency-based questions.\n5. Solve PYQs and review mistakes.\n\nFull verified lecture notes, chapter-specific question banks and PYQ solutions are content modules to be added; this starter screen does not contain all those materials yet.");}});}});
    }
    void pyq(){
        brand();content.addView(text("Previous Year Questions",25,Color.WHITE));content.addView(text("Choose a subject and chapter. Open official CBSE paper archive or ask AI to practise the topic.",13,MUTED));gap(content,10);
        Spinner subject=new Spinner(this);String[] names=courses.keySet().toArray(new String[0]);subject.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,names));subject.setSelection(Math.max(0,Arrays.asList(names).indexOf(currentSubject)));content.addView(subject);
        Spinner chapter=new Spinner(this);content.addView(chapter);
        TextView selected=text("Chapter-wise question practice",15,Color.WHITE);content.addView(selected);
        subject.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onNothingSelected(AdapterView<?> a){}public void onItemSelected(AdapterView<?> a,View v,int pos,long id){
            currentSubject=names[pos];List<String> items=courses.get(currentSubject);
            chapter.setAdapter(new ArrayAdapter<>(MainActivity.this,android.R.layout.simple_spinner_dropdown_item,items));
            chapter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onNothingSelected(AdapterView<?> x){}public void onItemSelected(AdapterView<?> x,View y,int index,long itemId){
                currentChapter=items.get(index);selected.setText(currentSubject+" • "+currentChapter);
            }});
        }});
        LinearLayout card=panel(content);heading(card,"PRACTISE");
        Button archive=button("Open CBSE previous-paper archive");card.addView(archive);
        archive.setOnClickListener(v->openUrl("https://www.cbse.gov.in/cbsenew/question-paper.html"));
        Button ai=button("Ask AI for chapter-wise PYQ practice");card.addView(ai);
        ai.setOnClickListener(v->{aiTutor();if(chatInput!=null)chatInput.setText("Give me 10 CBSE Class 10 previous-year style questions for "+currentSubject+", chapter "+currentChapter+". Include answers after the questions.");});
        card.addView(text("The archive contains official papers; generated practice is AI-created and is not represented as an official past paper.",12,MUTED));
    }
    void aiVideos(){
        brand();content.addView(text("AI Video Lessons",25,Color.WHITE));
        content.addView(text("Generate a short teaching script, then open topic videos from CBSE on YouTube.",13,MUTED));gap(content,10);
        Spinner subject=new Spinner(this);String[] names=courses.keySet().toArray(new String[0]);subject.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,names));subject.setSelection(Math.max(0,Arrays.asList(names).indexOf(currentSubject)));content.addView(subject);
        Spinner chapter=new Spinner(this);content.addView(chapter);
        subject.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onNothingSelected(AdapterView<?> a){}public void onItemSelected(AdapterView<?> a,View v,int pos,long id){
            currentSubject=names[pos];List<String> items=courses.get(currentSubject);
            chapter.setAdapter(new ArrayAdapter<>(MainActivity.this,android.R.layout.simple_spinner_dropdown_item,items));
            chapter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onNothingSelected(AdapterView<?> x){}public void onItemSelected(AdapterView<?> x,View y,int index,long itemId){currentChapter=items.get(index);}});
        }});
        Button script=button("Generate AI teaching script");content.addView(script);script.setOnClickListener(v->generateVideoScript());
        Button videos=button("Find CBSE topic videos");content.addView(videos);
        videos.setOnClickListener(v->openUrl("https://www.youtube.com/results?search_query="+encode("CBSE Class 10 "+currentSubject+" "+currentChapter)));
        videoScript=text("Choose a chapter to get started.",14,Color.WHITE);LinearLayout card=panel(content);card.addView(videoScript);
    }
    void generateVideoScript(){
        String provider=selectedProvider;String key=getPreferences(0).getString(keyPreference(provider),"");
        if(key.isEmpty()){Toast.makeText(this,"Add the "+provider+" API key in AI chat settings first.",Toast.LENGTH_LONG).show();return;}
        videoScript.setText("Creating your teaching script...");
        String prompt="Write a clear, engaging 2-minute teaching-video script for CBSE Class 10 "+currentSubject+", chapter "+currentChapter+". Include a short hook, concept explanation, one example and a recap. Do not claim it is an official video.";
        networkExecutor.execute(()->{
            try{
                ArrayList<ChatMessage> request=new ArrayList<>();request.add(new ChatMessage("user",prompt));
                String answer=requestAi(provider,key,request);
                runOnUiThread(()->videoScript.setText(answer));
            }catch(Exception e){runOnUiThread(()->videoScript.setText("Could not generate script: "+e.getMessage()));}
        });
    }
    void books(){
        brand();content.addView(text("Class 10 Books",25,Color.WHITE));content.addView(text("Choose a subject and chapter; open the official NCERT books library.",13,MUTED));gap(content,10);
        Spinner subject=new Spinner(this);String[] names=courses.keySet().toArray(new String[0]);subject.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,names));subject.setSelection(Math.max(0,Arrays.asList(names).indexOf(currentSubject)));content.addView(subject);
        Spinner chapter=new Spinner(this);content.addView(chapter);
        subject.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onNothingSelected(AdapterView<?> a){}public void onItemSelected(AdapterView<?> a,View v,int pos,long id){
            currentSubject=names[pos];List<String> items=courses.get(currentSubject);
            chapter.setAdapter(new ArrayAdapter<>(MainActivity.this,android.R.layout.simple_spinner_dropdown_item,items));
            chapter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onNothingSelected(AdapterView<?> x){}public void onItemSelected(AdapterView<?> x,View y,int index,long itemId){currentChapter=items.get(index);}});
        }});
        LinearLayout card=panel(content);heading(card,"OFFICIAL STUDY BOOKS");
        card.addView(text("Use NCERT's official textbook library for the latest textbooks. Select the matching class, subject and chapter on the NCERT site.",14,Color.WHITE));
        Button ncert=button("Open NCERT textbooks");card.addView(ncert);ncert.setOnClickListener(v->openUrl("https://ncert.nic.in/textbook.php"));
        Button epathshala=button("Open ePathshala");card.addView(epathshala);epathshala.setOnClickListener(v->openUrl("https://epathshala.nic.in/"));
    }
    String encode(String value){try{return URLEncoder.encode(value,"UTF-8");}catch(Exception e){return value;}}
    void openUrl(String value){startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse(value)));}
    void aiTutor(){
        content.removeAllViews();
        brand();content.addView(text("AI Tutor",26,Color.WHITE));
        content.addView(text("Gemini • ChatGPT • Claude",14,MUTED));gap(content,10);
        Button settings=button("Manage API keys");content.addView(settings);
        settings.setOnClickListener(v->apiSettings());
        String[] providers={"Gemini","ChatGPT","Claude"};
        Spinner model=new Spinner(this);
        model.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,providers));
        int saved=getPreferences(0).getInt("selected_provider",0);
        model.setSelection(saved);
        selectedProvider=providers[saved];
        content.addView(model);
        model.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
            public void onNothingSelected(AdapterView<?> parent){}
            public void onItemSelected(AdapterView<?> parent,View view,int position,long id){
                selectedProvider=providers[position];
                getPreferences(0).edit().putInt("selected_provider",position).apply();
            }
        });
        String key=getPreferences(0).getString(keyPreference(selectedProvider),"");
        if(key.isEmpty()){
            content.addView(text("Add a "+selectedProvider+" API key to start chatting.",14,MUTED));
            Button add=button("Set up API keys");content.addView(add);add.setOnClickListener(v->apiSettings());
            return;
        }
        LinearLayout card=panel(content);
        LinearLayout statusRow=new LinearLayout(this);
        TextView status=text(selectedProvider+" ready",13,GREEN);statusRow.addView(status);
        card.addView(statusRow);gap(card,5);
        ScrollView transcript=new ScrollView(this);
        transcript.setFillViewport(true);transcript.setBackground(bg(BG,12));
        chatMessages=new LinearLayout(this);chatMessages.setOrientation(1);
        chatMessages.setPadding(dp(10),dp(10),dp(10),dp(10));
        transcript.addView(chatMessages,new ScrollView.LayoutParams(-1,-2));
        card.addView(transcript,new LinearLayout.LayoutParams(-1,dp(360)));
        chatStatus=text("Ready when you are.",12,MUTED);card.addView(chatStatus);
        LinearLayout composer=new LinearLayout(this);composer.setOrientation(0);
        chatInput=new EditText(this);chatInput.setHint("Ask or attach a question image");
        chatInput.setTextColor(Color.WHITE);chatInput.setHintTextColor(MUTED);
        chatInput.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE|InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        chatInput.setMinLines(1);chatInput.setMaxLines(3);
        composer.addView(chatInput,new LinearLayout.LayoutParams(0,-2,1));
        Button image=button("Image");image.setTextSize(10);
        composer.addView(image,new LinearLayout.LayoutParams(-2,-2));
        image.setOnClickListener(v->{Intent pick=new Intent(Intent.ACTION_GET_CONTENT);pick.setType("image/*");startActivityForResult(pick,PICK_IMAGE);});
        sendButton=button("Send");composer.addView(sendButton,new LinearLayout.LayoutParams(-2,-2));
        sendButton.setOnClickListener(v->sendTutorMessage());
        card.addView(composer);renderChat();
        LinearLayout imageCard=panel(content);heading(imageCard,"GENERATE A STUDY IMAGE");
        imagePrompt=new EditText(this);imagePrompt.setHint("Describe a diagram or study illustration");
        imagePrompt.setTextColor(Color.WHITE);imagePrompt.setHintTextColor(MUTED);
        imageCard.addView(imagePrompt,new LinearLayout.LayoutParams(-1,dp(54)));
        Button generate=button("Generate an image (OpenAI key required)");
        imageCard.addView(generate);generate.setOnClickListener(v->generateImage());
    }
    String keyPreference(String provider){
        if(provider.equals("ChatGPT"))return "openai_api_key";
        if(provider.equals("Claude"))return "claude_api_key";
        return "gemini_api_key";
    }
    void apiSettings(){
        content.removeAllViews();brand();
        content.addView(text("AI API Keys",25,Color.WHITE));
        content.addView(text("Add one or more keys. Each provider may charge separately. Keys stay on this device; never share them.",14,MUTED));
        final EditText[] inputs=new EditText[3];
        String[] labels={"Gemini API key","OpenAI API key","Claude API key"};
        String[] prefs={"gemini_api_key","openai_api_key","claude_api_key"};
        for(int i=0;i<labels.length;i++){
            TextView label=text(labels[i],14,Color.WHITE);content.addView(label);
            EditText input=new EditText(this);inputs[i]=input;input.setSingleLine(true);
            input.setHint(getPreferences(0).contains(prefs[i])?"Saved — leave empty to keep":"Paste key");
            input.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
            input.setTextColor(Color.WHITE);input.setHintTextColor(MUTED);
            content.addView(input,new LinearLayout.LayoutParams(-1,dp(52)));
        }
        Button save=button("Save keys and return to AI Tutor");content.addView(save);
        save.setOnClickListener(v->{
            android.content.SharedPreferences.Editor edit=getPreferences(0).edit();
            for(int i=0;i<inputs.length;i++){
                String value=inputs[i].getText().toString().trim();
                if(!value.isEmpty())edit.putString(prefs[i],value);
            }
            edit.apply();aiTutor();
        });
        Button clear=button("Remove all saved API keys");content.addView(clear);
        clear.setOnClickListener(v->{getPreferences(0).edit().remove(prefs[0]).remove(prefs[1]).remove(prefs[2]).apply();aiTutor();});
        Button back=button("Back to Home");content.addView(back);back.setOnClickListener(v->showTab("Home"));
    }
    void renderChat(){
        if(chatMessages==null)return;
        chatMessages.removeAllViews();
        if(chatHistory.isEmpty()){
            TextView welcome=text("Namaste Ayush! Gemini, ChatGPT, ya Claude se sawal poochho. Image button se question ki photo bhi bhej sakte ho.",15,Color.WHITE);
            welcome.setPadding(dp(12),dp(11),dp(12),dp(11));
            welcome.setBackground(bg(PANEL,14));
            chatMessages.addView(welcome);
            return;
        }
        for(ChatMessage message:chatHistory){
            boolean user=message.role.equals("user");
            String value=(message.imageData.isEmpty()?"":"[Question image attached]\n")+message.text;
            TextView bubble=text(value,15,user?BG:Color.WHITE);
            bubble.setPadding(dp(12),dp(10),dp(12),dp(10));
            bubble.setBackground(bg(user?GREEN:PANEL,14));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
            lp.bottomMargin=dp(8);
            lp.leftMargin=dp(user?35:0);
            lp.rightMargin=dp(user?0:35);
            chatMessages.addView(bubble,lp);
        }
    }
    void sendTutorMessage(){
        if(chatInput==null||sendButton==null)return;
        String question=chatInput.getText().toString().trim();
        if(question.isEmpty()&&pendingImageData.isEmpty())return;
        final String provider=selectedProvider;
        final String apiKey=getPreferences(0).getString(keyPreference(provider),"");
        if(apiKey.isEmpty()){chatStatus.setText("Add your "+provider+" API key in Manage API keys.");return;}
        chatHistory.add(new ChatMessage("user",question,pendingImageData,pendingImageMime));
        pendingImageData="";
        pendingImageMime="image/jpeg";
        chatInput.setText("");
        renderChat();
        chatStatus.setText(provider+" is thinking...");
        sendButton.setEnabled(false);
        final ArrayList<ChatMessage> historySnapshot=new ArrayList<>(chatHistory);
        networkExecutor.execute(()->{
            try{
                String answer=requestAi(provider,apiKey,historySnapshot);
                runOnUiThread(()->{
                    chatHistory.add(new ChatMessage("model",answer));
                    renderChat();
                    chatStatus.setText("Ready when you are.");
                    if(sendButton!=null)sendButton.setEnabled(true);
                });
            }catch(Exception e){
                runOnUiThread(()->{
                    chatStatus.setText(provider+" request failed: "+e.getMessage());
                    if(sendButton!=null)sendButton.setEnabled(true);
                });
            }
        });
    }
    String tutorInstruction(){return "You are Ayush Pathak AI, a kind and accurate CBSE Class 10 tutor. Explain step by step in the student's language. Solve attached question images carefully. If unsure, say so.";}
    String requestAi(String provider,String apiKey,List<ChatMessage> history)throws Exception{
        JSONObject response;
        if(provider.equals("Gemini")){
            JSONArray contents=new JSONArray();
            for(ChatMessage message:history){
                JSONArray parts=new JSONArray().put(new JSONObject().put("text",message.text));
                if(!message.imageData.isEmpty())parts.put(new JSONObject().put("inline_data",new JSONObject().put("mime_type",message.imageMime).put("data",message.imageData)));
                contents.put(new JSONObject().put("role",message.role).put("parts",parts));
            }
            JSONObject instruction=new JSONObject().put("parts",new JSONArray().put(new JSONObject().put("text",tutorInstruction())));
            JSONObject body=new JSONObject().put("contents",contents).put("system_instruction",instruction);
            response=postJson("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent",body,"x-goog-api-key",apiKey);
            return response.getJSONArray("candidates").getJSONObject(0).getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text");
        }
        if(provider.equals("ChatGPT")){
            JSONArray messages=new JSONArray().put(new JSONObject().put("role","system").put("content",tutorInstruction()));
            for(ChatMessage message:history){
                String role=message.role.equals("model")?"assistant":message.role;
                if(message.imageData.isEmpty())messages.put(new JSONObject().put("role",role).put("content",message.text));
                else{
                    JSONArray parts=new JSONArray().put(new JSONObject().put("type","text").put("text",message.text));
                    parts.put(new JSONObject().put("type","image_url").put("image_url",new JSONObject().put("url","data:"+message.imageMime+";base64,"+message.imageData)));
                    messages.put(new JSONObject().put("role",role).put("content",parts));
                }
            }
            JSONObject body=new JSONObject().put("model","gpt-4o-mini").put("messages",messages);
            response=postJson("https://api.openai.com/v1/chat/completions",body,"Authorization","Bearer "+apiKey);
            return response.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content");
        }
        JSONArray messages=new JSONArray();
        for(ChatMessage message:history){
            String role=message.role.equals("model")?"assistant":"user";
            JSONArray blocks=new JSONArray();
            if(!message.text.isEmpty())blocks.put(new JSONObject().put("type","text").put("text",message.text));
            if(!message.imageData.isEmpty())blocks.put(new JSONObject().put("type","image").put("source",new JSONObject().put("type","base64").put("media_type",message.imageMime).put("data",message.imageData)));
            messages.put(new JSONObject().put("role",role).put("content",blocks));
        }
        JSONObject claudeBody=new JSONObject().put("model","claude-sonnet-4-5-20250929").put("max_tokens",2048).put("system",tutorInstruction()).put("messages",messages);
        response=postJson("https://api.anthropic.com/v1/messages",claudeBody,"x-api-key",apiKey,"anthropic-version","2023-06-01");
        return response.getJSONArray("content").getJSONObject(0).getString("text");
    }
    JSONObject postJson(String endpoint,JSONObject payload,String...headers)throws Exception{
        HttpURLConnection connection=(HttpURLConnection)new URL(endpoint).openConnection();
        connection.setRequestMethod("POST");connection.setConnectTimeout(20000);connection.setReadTimeout(45000);
        connection.setDoOutput(true);connection.setRequestProperty("Content-Type","application/json; charset=UTF-8");
        for(int i=0;i+1<headers.length;i+=2)connection.setRequestProperty(headers[i],headers[i+1]);
        try(OutputStream out=connection.getOutputStream()){out.write(payload.toString().getBytes(StandardCharsets.UTF_8));}
        int code=connection.getResponseCode();
        InputStream stream=code>=200&&code<300?connection.getInputStream():connection.getErrorStream();
        if(stream==null){connection.disconnect();throw new IllegalStateException("AI provider returned HTTP "+code);}
        StringBuilder body=new StringBuilder();
        try(BufferedReader reader=new BufferedReader(new InputStreamReader(stream,StandardCharsets.UTF_8))){
            String line;while((line=reader.readLine())!=null)body.append(line);
        }finally{connection.disconnect();}
        JSONObject result=new JSONObject(body.toString());
        if(code<200||code>=300){
            JSONObject error=result.optJSONObject("error");
            String detail=error==null?"HTTP "+code:error.optString("message",error.optString("type","HTTP "+code));
            throw new IllegalStateException(detail);
        }
        return result;
    }
    void generateImage(){
        if(imagePrompt==null)return;
        String prompt=imagePrompt.getText().toString().trim();
        if(prompt.isEmpty()){imagePrompt.setError("Describe an educational image");return;}
        String key=getPreferences(0).getString("openai_api_key","");
        if(key.isEmpty()){Toast.makeText(this,"Add an OpenAI key in API settings first.",Toast.LENGTH_LONG).show();return;}
        imagePrompt.setEnabled(false);
        networkExecutor.execute(()->{
            try{
                JSONObject request=new JSONObject().put("model","gpt-image-1").put("prompt",prompt).put("size","1024x1024");
                JSONObject result=postJson("https://api.openai.com/v1/images/generations",request,"Authorization","Bearer "+key);
                byte[] bytes=Base64.decode(result.getJSONArray("data").getJSONObject(0).getString("b64_json"),Base64.DEFAULT);
                Bitmap bitmap=BitmapFactory.decodeByteArray(bytes,0,bytes.length);
                runOnUiThread(()->{
                    imagePrompt.setEnabled(true);
                    if(bitmap!=null){
                        ImageView preview=new ImageView(this);preview.setImageBitmap(bitmap);preview.setAdjustViewBounds(true);
                        new AlertDialog.Builder(this).setTitle("Generated image").setView(preview).setPositiveButton("Close",null).show();
                    }
                });
            }catch(Exception e){runOnUiThread(()->{imagePrompt.setEnabled(true);Toast.makeText(this,"Image generation failed: "+e.getMessage(),Toast.LENGTH_LONG).show();});}
        });
    }
    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data){
        super.onActivityResult(requestCode,resultCode,data);
        if(requestCode!=PICK_IMAGE||resultCode!=RESULT_OK||data==null||data.getData()==null)return;
        final android.net.Uri uri=data.getData();
        if(chatStatus!=null)chatStatus.setText("Reading question image...");
        networkExecutor.execute(()->{
            try{
                BitmapFactory.Options bounds=new BitmapFactory.Options();bounds.inJustDecodeBounds=true;
                try(InputStream in=getContentResolver().openInputStream(uri)){BitmapFactory.decodeStream(in,null,bounds);}
                int sample=1;
                while(bounds.outWidth/sample>1400||bounds.outHeight/sample>1400)sample*=2;
                BitmapFactory.Options options=new BitmapFactory.Options();options.inSampleSize=sample;
                Bitmap bitmap;
                try(InputStream in=getContentResolver().openInputStream(uri)){bitmap=BitmapFactory.decodeStream(in,null,options);}
                if(bitmap==null)throw new IllegalStateException("Could not read image");
                ByteArrayOutputStream out=new ByteArrayOutputStream();bitmap.compress(Bitmap.CompressFormat.JPEG,82,out);bitmap.recycle();
                String encoded=Base64.encodeToString(out.toByteArray(),Base64.NO_WRAP);
                runOnUiThread(()->{
                    pendingImageData=encoded;pendingImageMime="image/jpeg";
                    if(chatStatus!=null)chatStatus.setText("Question image attached. Add a prompt or press Send.");
                });
            }catch(Exception e){runOnUiThread(()->{if(chatStatus!=null)chatStatus.setText("Could not read image: "+e.getMessage());});}
        });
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
        brand();content.addView(text("Sample Papers + Solutions",25,Color.WHITE));content.addView(text("Official CBSE sample papers and marking schemes by subject",13,MUTED));gap(content,10);
        String[] ss={"Mathematics Standard","Science","Social Science","English","Hindi A","Hindi B","IT 402"};
        for(final String s:ss){
            LinearLayout c=panel(content);c.addView(text(s,17,Color.WHITE));c.addView(text("Official sample paper + marking scheme",12,MUTED));
            Button open=button("Open official CBSE sample papers");c.addView(open);
            open.setOnClickListener(new View.OnClickListener(){public void onClick(View v){openUrl("https://cbseacademic.nic.in/sqp_classx_2026-27.html");}});
            Button solve=button("Ask AI to explain a question");c.addView(solve);
            solve.setOnClickListener(v->{currentSubject=s;aiTutor();if(chatInput!=null)chatInput.setText("Help me solve and explain a Class 10 "+s+" sample-paper question step by step.");});
        }
    }
    @Override protected void onDestroy(){if(timer!=null)timer.cancel();if(tts!=null)tts.shutdown();networkExecutor.shutdownNow();super.onDestroy();}
}
