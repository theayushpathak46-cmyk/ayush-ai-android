package com.ayushai.studycoach;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.speech.tts.TextToSpeech;
import android.text.InputType;
import android.view.*;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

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
    final ArrayList<ChatMessage> chatHistory=new ArrayList<>();
    final ExecutorService networkExecutor=Executors.newSingleThreadExecutor();
    LinearLayout chatMessages;
    TextView chatStatus;
    EditText chatInput;
    Button sendButton;

    static class ChatMessage {
        final String role;
        final String text;
        ChatMessage(String role,String text){this.role=role;this.text=text;}
    }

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
        String[] tabs={"Home","Classroom","AI Tutor","Daily Plan","Progress","Papers"};
        for(final String s:tabs){Button b=button(s);b.setTextSize(10);b.setPadding(0,0,0,0);nav.addView(b,new LinearLayout.LayoutParams(0,-1,1));b.setOnClickListener(new View.OnClickListener(){public void onClick(View v){showTab(s);}});}
    }
    void showTab(String tab){currentTab=tab;content.removeAllViews();
        if(tab.equals("Home"))home(); else if(tab.equals("Classroom"))classroom(); else if(tab.equals("AI Tutor"))aiTutor(); else if(tab.equals("Daily Plan"))daily(); else if(tab.equals("Progress"))progress(); else papers();
    }
    void brand(){TextView t=text("AYUSH AI   •   CLASS 10 / BOARD 2027",12,GREEN);t.setTypeface(null,Typeface.BOLD);content.addView(t);gap(content,8);}
    void home(){
        brand();TextView h=text("Hello, Ayush 👋",27,Color.WHITE);h.setTypeface(null,1);content.addView(h);content.addView(text("Your simple study space. One step at a time.",14,MUTED));gap(content,17);
        LinearLayout c=panel(content);heading(c,"CONTINUE LEARNING");c.addView(text("Mathematics – Standard (041)",20,Color.WHITE));c.addView(text("Choose a chapter in Classroom to continue.",13,MUTED));Button go=button("Open Classroom");c.addView(go);go.setOnClickListener(new View.OnClickListener(){public void onClick(View v){showTab("Classroom");}});
        LinearLayout grid=panel(content);heading(grid,"YOUR STUDY TOOLS");String[][] tools={{"📚  Chapter Classroom","Lessons, summaries and practice"},{"🗓  Daily Study Plan","What to study and how"},{"📈  Progress Report","Track completed chapters"},{"📝  Sample Papers","Practice and check answers"}};
        for(String[] item:tools){TextView row=text(item[0]+"\n"+item[1],16,Color.WHITE);row.setPadding(0,dp(8),0,dp(8));grid.addView(row);}
        LinearLayout ai=panel(content);heading(ai,"VOICE COACH");ai.addView(text("Select a chapter and tap “Read lesson aloud” to hear the lesson text.",14,Color.WHITE));Button speak=button("Speak study motivation");ai.addView(speak);speak.setOnClickListener(new View.OnClickListener(){public void onClick(View v){if(tts!=null)tts.speak("You can do this, Ayush. Focus on one small task at a time. Start your study session now.",TextToSpeech.QUEUE_FLUSH,null,"home");}});
        LinearLayout tutor=panel(content);heading(tutor,"AI STUDY TUTOR");tutor.addView(text("Ask questions about your Class 10 subjects and get explanations.",14,Color.WHITE));Button ask=button("Open full-screen AI Tutor");tutor.addView(ask);ask.setOnClickListener(new View.OnClickListener(){public void onClick(View v){showTab("AI Tutor");}});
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
    void aiTutor(){
        brand();
        content.addView(text("AI Study Tutor",26,Color.WHITE));
        content.addView(text("Your Class 10 learning companion",14,MUTED));
        gap(content,12);

        final String savedKey=getPreferences(0).getString("gemini_api_key","");
        if(savedKey.isEmpty()){
            LinearLayout setup=panel(content);
            heading(setup,"CONNECT GEMINI");
            setup.addView(text("Paste your Gemini API key to start chatting. Get a key at Google AI Studio. The key is stored on this device and sent to Google to answer your questions.",14,Color.WHITE));
            gap(setup,8);
            final EditText keyInput=new EditText(this);
            keyInput.setSingleLine(true);
            keyInput.setHint("Gemini API key");
            keyInput.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
            keyInput.setTextColor(Color.WHITE);
            keyInput.setHintTextColor(MUTED);
            setup.addView(keyInput,new LinearLayout.LayoutParams(-1,dp(52)));
            Button save=button("Save key and start chatting");
            setup.addView(save);
            save.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                String key=keyInput.getText().toString().trim();
                if(key.isEmpty()){keyInput.setError("Enter your Gemini API key");return;}
                getPreferences(0).edit().putString("gemini_api_key",key).apply();
                showTab("AI Tutor");
            }});
            setup.addView(text("Never share your API key. You can remove or replace it in this screen.",12,MUTED));
            return;
        }

        LinearLayout chatPanel=panel(content);
        LinearLayout top=new LinearLayout(this);
        top.setOrientation(0);
        TextView connected=text("Gemini connected",13,GREEN);
        connected.setTypeface(null,Typeface.BOLD);
        top.addView(connected,new LinearLayout.LayoutParams(0,-2,1));
        Button change=button("Change key");
        change.setTextSize(11);
        top.addView(change);
        change.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
            getPreferences(0).edit().remove("gemini_api_key").apply();
            showTab("AI Tutor");
        }});
        chatPanel.addView(top);
        gap(chatPanel,6);

        ScrollView transcript=new ScrollView(this);
        transcript.setFillViewport(true);
        transcript.setBackground(bg(BG,12));
        chatMessages=new LinearLayout(this);
        chatMessages.setOrientation(1);
        chatMessages.setPadding(dp(10),dp(10),dp(10),dp(10));
        transcript.addView(chatMessages,new ScrollView.LayoutParams(-1,-2));
        chatPanel.addView(transcript,new LinearLayout.LayoutParams(-1,dp(390)));

        chatStatus=text("Ready when you are.",12,MUTED);
        chatPanel.addView(chatStatus);
        gap(chatPanel,5);
        LinearLayout composer=new LinearLayout(this);
        composer.setOrientation(0);
        chatInput=new EditText(this);
        chatInput.setHint("Ask a study question...");
        chatInput.setTextColor(Color.WHITE);
        chatInput.setHintTextColor(MUTED);
        chatInput.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE|InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        chatInput.setMinLines(1);
        chatInput.setMaxLines(4);
        composer.addView(chatInput,new LinearLayout.LayoutParams(0,-2,1));
        sendButton=button("Send");
        composer.addView(sendButton,new LinearLayout.LayoutParams(-2,-2));
        sendButton.setOnClickListener(new View.OnClickListener(){public void onClick(View v){sendTutorMessage();}});
        chatInput.setOnEditorActionListener((v,actionId,event)->{sendTutorMessage();return true;});
        chatPanel.addView(composer);
        renderChat();
    }
    void renderChat(){
        if(chatMessages==null)return;
        chatMessages.removeAllViews();
        if(chatHistory.isEmpty()){
            TextView welcome=text("Namaste Ayush! Main tumhara AI study tutor hoon. Kisi bhi subject ka sawal poochho.",15,Color.WHITE);
            welcome.setPadding(dp(12),dp(11),dp(12),dp(11));
            welcome.setBackground(bg(PANEL,14));
            chatMessages.addView(welcome);
            return;
        }
        for(ChatMessage message:chatHistory){
            boolean user=message.role.equals("user");
            TextView bubble=text(message.text,15,user?BG:Color.WHITE);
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
        if(question.isEmpty())return;
        final String apiKey=getPreferences(0).getString("gemini_api_key","");
        if(apiKey.isEmpty()){showTab("AI Tutor");return;}
        chatHistory.add(new ChatMessage("user",question));
        chatInput.setText("");
        renderChat();
        chatStatus.setText("Gemini is thinking...");
        sendButton.setEnabled(false);
        networkExecutor.execute(()->{
            try{
                String answer=requestGemini(apiKey);
                runOnUiThread(()->{
                    chatHistory.add(new ChatMessage("model",answer));
                    renderChat();
                    chatStatus.setText("Ready when you are.");
                    if(sendButton!=null)sendButton.setEnabled(true);
                });
            }catch(Exception e){
                runOnUiThread(()->{
                    chatStatus.setText("Gemini request failed: "+e.getMessage());
                    if(sendButton!=null)sendButton.setEnabled(true);
                });
            }
        });
    }
    String requestGemini(String apiKey)throws Exception{
        JSONArray contents=new JSONArray();
        for(ChatMessage message:chatHistory){
            JSONArray parts=new JSONArray().put(new JSONObject().put("text",message.text));
            contents.put(new JSONObject().put("role",message.role).put("parts",parts));
        }
        JSONArray instructionParts=new JSONArray().put(new JSONObject().put("text","You are AYUSH AI, a kind and accurate Class 10 study tutor. Explain concepts step by step in the student's language. If unsure, say so."));
        JSONObject systemInstruction=new JSONObject().put("parts",instructionParts);
        JSONObject payload=new JSONObject().put("contents",contents).put("systemInstruction",systemInstruction);
        URL url=new URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent");
        HttpURLConnection connection=(HttpURLConnection)url.openConnection();
        connection.setRequestMethod("POST");
        connection.setConnectTimeout(20000);
        connection.setReadTimeout(30000);
        connection.setDoOutput(true);
        connection.setRequestProperty("Content-Type","application/json; charset=UTF-8");
        connection.setRequestProperty("x-goog-api-key",apiKey);
        try(OutputStream out=connection.getOutputStream()){out.write(payload.toString().getBytes(StandardCharsets.UTF_8));}
        int code=connection.getResponseCode();
        InputStream stream=code>=200&&code<300?connection.getInputStream():connection.getErrorStream();
        if(stream==null)throw new IllegalStateException("Gemini returned HTTP "+code);
        StringBuilder response=new StringBuilder();
        try(BufferedReader reader=new BufferedReader(new InputStreamReader(stream,StandardCharsets.UTF_8))){
            String line;
            while((line=reader.readLine())!=null)response.append(line);
        }finally{connection.disconnect();}
        JSONObject result=new JSONObject(response.toString());
        if(code<200||code>=300){
            JSONObject error=result.optJSONObject("error");
            String message=error==null?"HTTP "+code:error.optString("message","HTTP "+code);
            throw new IllegalStateException(message);
        }
        return result.getJSONArray("candidates").getJSONObject(0).getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text");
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
    @Override protected void onDestroy(){if(timer!=null)timer.cancel();if(tts!=null)tts.shutdown();networkExecutor.shutdownNow();super.onDestroy();}
}
