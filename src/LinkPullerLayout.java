import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.net.*;
import java.io.*;

public class LinkPullerLayout implements ActionListener {
    //all of the J objects that are used for layout that we need
    private JFrame mainFrame;
    private JLabel statusLabel;
    private JLabel filterLabel;
    private JPanel controlPanel;
    private JTextArea linkOutput;
    private JTextArea urlInput;
    private JTextArea filterInput;//typing area
    private int WIDTH=800;
    private int HEIGHT=700;


    public LinkPullerLayout() {
        prepareGUI();
    }

    public static void main(String[] args) {
        //object for link puller
        LinkPullerLayout linkPuller = new LinkPullerLayout();
        linkPuller.showEventDemo();
    }
    private void prepareGUI() {
        //main frame added
        mainFrame = new JFrame("LinkPullerLayout");
        mainFrame.setSize(WIDTH, HEIGHT);
        mainFrame.setLayout(new BorderLayout());

        //text area stuff

        statusLabel = new JLabel("Input: ");
        urlInput = new JTextArea(1,50);
        linkOutput = new JTextArea();
        //set color to make it look nice and spicy extension
        linkOutput.setBackground(new Color(204, 229, 255)); // cite: learned this from https://javatechniques.com/blog/setting-jtextpane-font-and-color/
        linkOutput.setEditable(false);
        JPanel inputPanel = new JPanel();
        //add labels
        inputPanel.add(statusLabel);
        inputPanel.add(urlInput);


        //make it scrollable
        JScrollPane scrollPane = new JScrollPane(linkOutput);




        mainFrame.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent windowEvent) {
                System.exit(0);
            }
        });
        controlPanel = new JPanel();
        JPanel topPanel = new JPanel();
        //organizing panels
        topPanel.setLayout(new GridLayout(2,1));
        topPanel.add(inputPanel);
        topPanel.add(controlPanel);
        //adding the panels to the whole screen

        //up, a grid layout inside a border layout basically
        mainFrame.add(topPanel, BorderLayout.NORTH);
        mainFrame.add(scrollPane, BorderLayout.CENTER);

        //very important, make sure u can actually see stuff

        mainFrame.setVisible(true);
    }

    private void showEventDemo() {
        //making the buttons
        JButton submitButton = new JButton("Submit");
        JButton resetButton = new JButton("Reset");
        JButton refineButton = new JButton("Refine");

        //what each button is for
        submitButton.setActionCommand("Submit");
        resetButton.setActionCommand("Reset");
        refineButton.setActionCommand("Refine");

        //listen for click
        submitButton.addActionListener(new ButtonClickListener());
        resetButton.addActionListener(new ButtonClickListener());
        refineButton.addActionListener(new ButtonClickListener());


        //add all the stuff to the screen
        controlPanel.add(submitButton);
        controlPanel.add(resetButton);

        filterLabel = new JLabel("Filter: ");
        controlPanel.add(filterLabel);
        filterInput = new JTextArea(1,10);
        controlPanel.add(filterInput);

        controlPanel.add(refineButton);

        //important once again
        mainFrame.setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

    }

    private class ButtonClickListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            String command = e.getActionCommand();

            /*if submit or refine is clicked, it searches for links,
            I did both so I could submit, see all, then enter key word,
            then hit refine, see all links that match
             */
            if (command.equals("Submit") || command.equals("Refine"))  {
                linkOutput.setText("");
                String website = (urlInput.getText());

                String filterWord = "";
                if(command.equals("Refine")) {
                    filterWord = filterInput.getText();

                }

                try {
                    URL websiteURL = new URL(website);

                    URLConnection urlc = websiteURL.openConnection();
                    urlc.setRequestProperty("User-Agent", "Mozilla 5.0 (Windows; U; " + "Windows NT 5.1; en-US; rv:1.8.0.11) ");
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(urlc.getInputStream()));
                    String line;
                    //counter, total links, spacing for spicy extension counting links, look nice etc.
                    int counter = 0;
                    int totalLinks = 0;
                    int spacing = 0;
                    while ((line = reader.readLine()) != null) {
                        //starting point of a link
                        int start = line.indexOf("href=");
                        //while loop for if link is found
                        while (start != -1) {
                            start += 5;
                            //search for whether its a single quote or double that encloses the link
                            char singleDouble = line.charAt(start);
                            //add one to start after the href=" or href='
                            start++;
                            int end = line.indexOf(singleDouble, start);
                            //if no link is found, break, end the while loop and go to next line
                            if (end == -1) {
                                break;
                            }
                            //link is from the start point, href, to end,' or ",
                            String theLink = line.substring(start, end);

                            //partial link check/fix
                            //if the link is partial, add the original url, like the base one to it
                            if (!(theLink.contains(":")) || (theLink.startsWith(".")) || (theLink.startsWith("/")) || (theLink.startsWith("#"))) {
                                theLink = new URL(websiteURL, theLink).toString();
                            }
                            totalLinks++;
                            //check if link has the filter word, and if so, add 1 too link counter
                            if(theLink.contains(filterWord)) {
                                linkOutput.setText(linkOutput.getText() + theLink + "\n");
                                spacing++;
                                counter++;

                                if ((spacing == 2)) {
                                    linkOutput.setText(linkOutput.getText() + "\n");
                                    spacing = 0;
                                }
                            }
                        /*now search for more link starting from the end, so
                        it can print multiple in the same line */
                            start = line.indexOf("href=", end + 1);
                        }
                    }
                    reader.close();
                    if(totalLinks == 0) {
                        linkOutput.setText("No links found from the URL! Bummer!");
                    }
                    else if (counter == 1)
                    {
                        linkOutput.setText(linkOutput.getText() + "\n1 link found. That is pretty niche!");
                    }
                    else
                    {
                        linkOutput.setText(linkOutput.getText() + "\n" + counter + " links found");

                        if(counter == 0) {
                            linkOutput.setText(linkOutput.getText() + "\n" + "Your filter word matched no links! Try a more common one!");
                        }

                    }

                }
                catch (MalformedURLException ex) {
                    linkOutput.setText("Please enter a valid URL!");
                }
                catch (Exception ex) {
                    System.out.println("Could not read this website! That's unfortunate! " + ex.getMessage());
                }
            }
            else if (command.equals("Reset")) {
                urlInput.setText("");
                linkOutput.setText("");
                filterInput.setText("");

            }
            //
        }
    }
}