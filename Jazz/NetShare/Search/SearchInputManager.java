package Jazz.NetShare.Search;

import com.sun.java.util.collections.*;
import java.awt.Color;
import java.awt.Insets;
import java.awt.CardLayout;
import java.awt.GridLayout;
import java.awt.FlowLayout;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.border.*;

import com.limegroup.gnutella.MediaType;
import com.limegroup.gnutella.xml.*;
import Jazz.NetShare.*;
import com.limegroup.gnutella.xml.gui.*;

/**
 * This class manages the search input area of the search window,
 * including the various text fields for each category for the 
 * current search type and the radio buttons for selecting the search 
 * type.
 */
final class SearchInputManager {
    
    /** The color to user for the top of the fade, equal to the 
     *  background.
     */
    private final Color BACK_COLOR;
    
    /** The color to use for the bottom of the fade.. 
     */
    private final Color FADE_COLOR = new Color(135, 146, 185);
    
    /** The number of steps to use in the fade interpolation.
     */
    private final int FADE_STEPS = 62;
    
    /** Constant for <tt>JTextField</tt> for the search field.
     */
    private final JTextField SEARCH_FIELD = new JTextField(15);
    
    /** Constant <tt>JButton</tt> for the search button.
     */
    private final JButton SEARCH_BUTTON = 
        new JButton(GUIMediator.getStringResource("SEARCH_SEARCH_BUTTON_LABEL"));
    
    /** Constant <tt>JButton</tt> for the stop button.
     */
    private final JButton STOP_BUTTON = 
        new JButton(GUIMediator.getStringResource("SEARCH_STOP_BUTTON_LABEL"));
    
    /** The button group of type specifying radio buttons.
     */
    private ButtonGroup radioGroup;
    
    /** The panel that contains the search box and options.
     */
    private final JPanel SEARCH_BOX_PANEL = new BoxPanel(BoxPanel.Y_AXIS);
    
    /** The Label for the default search field.
     */
    private final JLabel DEFAULT_SEARCH_LABEL = 
        new JLabel("", SwingConstants.LEADING);
    
    /** All these Data Structures lying around is disconcerting.  Going to
     *  centralize everything in here.
     */
    private final SchemaMapper SCHEMA_MAPPER = new SchemaMapper();
    
    /** Constant handle to the <tt>StandardSearchView</tt> mediator class.
     */
    //private final StandardSearchView SEARCH_MEDIATOR;
    
    /** Constant for the search panel <tt>CardLayout</tt>.
     */	 
    private final CardLayout SEARCH_CARDS = new CardLayout();
    
    /** Used for switching between different search types.
     */
    private final JPanel MAIN_PANEL = new JPanel(SEARCH_CARDS);
    
    /** The array of NamedMediaTypes.
     */
    private NamedMediaType[] namedMediaTypes;
    
    /** Set by the radio buttons when they are chosen.  Use this to set the
     *  appropriate filter on the search.
     */
    private int mediaIndexToUse;
    
    private static final String DEFAULT_SEARCH_KEY = "default";
    
    /**
     * Constructs a new search input manager class, including all displayed
     * elements for search input.
     *
     * @param ssv the <tt>StandardSearchView</tt> mediator class
     */
    SearchInputManager() {
        //SEARCH_MEDIATOR = ssv;
        BACK_COLOR = MAIN_PANEL.getBackground();
        
        // create radio buttons for specific searches
        // *--------------------------------------------------------------------
        // currently we hard code the number of fields.  this may be a practical
        // limitation in the future....
        JPanel[] radioPanels;
        radioGroup = new ButtonGroup();
        List cumulativeList = 
            NamedMediaType.convertMediaTypes(MediaType.getDefaultMediaTypes());
        //add the schemas
        LimeXMLSchemaRepository rep = LimeXMLSchemaRepository.instance();
        String[] schemas = rep.getAvailableSchemaURIs();
        for (int i = 0; i < schemas.length; i++) {
            String schemaURI = schemas[i];
            // the method name below is not accurate as, in fact, it returns
            // a non-localized identifier name for the XSD schema
            String schemaStr = LimeXMLSchema.getDisplayString(schemaURI);
            if (!NamedMediaType.isDefaultType(schemaStr)){ //not default type
                // Note that there is no resource key defined, so the
                // NamedMediaType constructor will capitalize the media type
                // name to form a default name
                NamedMediaType n =
                    new NamedMediaType(new MediaType(schemaStr, null, null));
                cumulativeList.add(n); // this may not be really added
            }
        }
        namedMediaTypes = new NamedMediaType[cumulativeList.size()];
        cumulativeList.toArray(namedMediaTypes);
        radioPanels = new JPanel[namedMediaTypes.length];
        for (int i = 0; i < namedMediaTypes.length; i++) {
            radioPanels[i] = new JPanel(new GridLayout(1, 0, 0, 0));
            radioPanels[i].setOpaque(false);
        }
        for (int i = 0; i < namedMediaTypes.length; i++) {
            final String typeString = namedMediaTypes[i].toString();
            final String type = namedMediaTypes[i].getUnderLyingMediaType().toString();
            JRadioButton button = new JRadioButton(typeString);
            button.setForeground(Color.white);
            button.setOpaque(false);
            button.setActionCommand(type);
            button.addActionListener(new RadioButtonListener(i));
            radioGroup.add(button);
            radioPanels[i / 2].add(button);
            if (i == 0)
                button.setSelected(true);
        }
        Box radioBox = new Box(BoxLayout.Y_AXIS);
        for (int i = 0; i < radioPanels.length; i++)
            radioBox.add(radioPanels[i]);
        JPanel radioPanel = new JPanel();
        radioPanel.setBackground(FADE_COLOR);
        radioPanel.add(radioBox);
        
        SEARCH_BUTTON.setToolTipText
            (GUIMediator.getStringResource("SEARCH_SEARCH_BUTTON_TIP"));
        STOP_BUTTON.setToolTipText
            (GUIMediator.getStringResource("SEARCH_STOP_BUTTON_TIP"));   
        
        // add the default view...
        JPanel defaultSearch = new DitherPanel(BACK_COLOR, FADE_COLOR, FADE_STEPS);
        JPanel defaultSearchInner = new JPanel();
        defaultSearchInner.setOpaque(false);
        
        Border lineBorder = BorderFactory.createLineBorder(Color.white, 0);
        String fileNameString =
        GUIMediator.getStringResource("SEARCH_DEFAULT_FIELD_TITLE");
        TitledBorder border = BorderFactory.createTitledBorder(lineBorder, 
                                                               fileNameString);
        border.setTitleColor(Color.black);
        
        SEARCH_FIELD.setBackground(Color.white);
        DEFAULT_SEARCH_LABEL.setForeground(Color.black);
        DEFAULT_SEARCH_LABEL.setText(""+namedMediaTypes[0]);
        DEFAULT_SEARCH_LABEL.setOpaque(false);
        
        defaultSearchInner.add(SEARCH_FIELD);
        defaultSearchInner.setBorder(border);
        defaultSearch.add(DEFAULT_SEARCH_LABEL);
        defaultSearch.add(defaultSearchInner);
        defaultSearch.setOpaque(false);
        MAIN_PANEL.add(defaultSearch, DEFAULT_SEARCH_KEY);
        
        //add schema items
        JScrollPane scroller;
        ActionListener xmlSearchListener = new SearchListener();
        for (int i = 0; i < schemas.length; i++) {
            // get the URI and string and associate them in a map...
            String schemaURI = schemas[i];
            String schemaStr = LimeXMLSchema.getDisplayString(schemaURI);
            SCHEMA_MAPPER.associateActionWithSchemaURI(schemaStr, schemaURI);
            
            // put them in the stack of cards....
            LimeXMLSchema schema = rep.getSchema(schemaURI);
            InputPanel inputPanel = new InputPanel(schema, xmlSearchListener);
            inputPanel.setOpaque(false);
            scroller = new DitherScrollPane(inputPanel,
                BACK_COLOR, FADE_COLOR, FADE_STEPS);
            scroller.getViewport().setOpaque(false);
            MAIN_PANEL.add(scroller, schemaStr);
            SCHEMA_MAPPER.associateActionWithInputPanel(schemaStr, inputPanel);
        }
        // set the default view....
        SEARCH_CARDS.show(MAIN_PANEL, DEFAULT_SEARCH_KEY);
        
        Box lowerPanel = new Box(BoxLayout.X_AXIS);
        SEARCH_BUTTON.setMargin(new Insets(0,0,0,0));
        STOP_BUTTON.setMargin(new Insets(0,0,0,0));
        lowerPanel.add(SEARCH_BUTTON);
        lowerPanel.add(STOP_BUTTON);
        
        JPanel innerRadio = new BoxPanel(BoxLayout.Y_AXIS);
        innerRadio.setOpaque(false);
        innerRadio.setBorder(BorderFactory.createEtchedBorder());
        innerRadio.add(radioPanel);
        
        JPanel outer = new BoxPanel(BoxLayout.Y_AXIS);
        outer.add(MAIN_PANEL);
        outer.add(innerRadio);
        
        SEARCH_BOX_PANEL.add(outer);
        SEARCH_BOX_PANEL.add(lowerPanel); 
        
        SEARCH_BUTTON.addActionListener(new SearchListener());
        SEARCH_FIELD.addActionListener(new SearchListener());
        STOP_BUTTON.addActionListener(new StopListener());
    }
     
    /**
     * Returns the <tt>JComponent</tt> instance containing the UI elements
     * for the search input section of the search tab.
     *
     * @return the <tt>JComponent</tt> instance containing the UI elements
     *  for the search input section of the search tab
     */
    JComponent getSearchBoxPanel() {
        return SEARCH_BOX_PANEL;
    }
    
    /**
     * Returns the string currently in the search field.
     *
     * @return the string currently in the search field
     */
    String getSearchString() {
        return SEARCH_FIELD.getText().trim();
    }
    
    /**
     * Sets the search string in the search field.
     *
     * @param searchString the string to load into the search field
     */
    void setSearchString(String searchString) {
        SEARCH_FIELD.setText(searchString);
    }
    
    /**
     * Notifies the search window of the current connection status,
     * making any necessary changes as a result, such as the 
     * enabled/disabled status of the search button.
     *
     * @param connected the connected status of the client
     */
    void setConnected(final boolean connected) {
        SEARCH_BUTTON.setEnabled(connected);
    }
    
    /**
     * Returns the currently selected <tt>MediaType</tt> for the search 
     * input panel.
     *
     * @return the currently selected <tt>MediaType</tt> for the search 
     *  input panel
     */
    MediaType getSelectedMediaType() {
        return namedMediaTypes[mediaIndexToUse].getUnderLyingMediaType();
    }
    
    /**
     * Returns the currently selected <tt>InputPanel</tt> instance.
     * 
     * @return  the currently selected <tt>InputPanel</tt> instance
    */

    InputPanel getCurrentInputPanel() {
        String action = radioGroup.getSelection().getActionCommand();
        return SCHEMA_MAPPER.getActionInputPanelAssociation(action);		
    }
    
    /**
     * The listener for the radio buttons.
     */
    private class RadioButtonListener implements ActionListener {
        
        private final int MEDIA_INDEX;
        
        /** @param  mediaTypeIndex fill this in so you can associate it with 
         *  MediaType.
         */
        public RadioButtonListener(int mediaTypeIndex) {
            MEDIA_INDEX = mediaTypeIndex;
        }
        
        public void actionPerformed(ActionEvent e) {
            mediaIndexToUse = MEDIA_INDEX;
            String schemaURI = 
                SCHEMA_MAPPER.getActionSchemaAssociation(e.getActionCommand());
            if (schemaURI != null)
                SEARCH_CARDS.show(MAIN_PANEL, e.getActionCommand());
            else {
                DEFAULT_SEARCH_LABEL.setText(""+namedMediaTypes[MEDIA_INDEX]);
                SEARCH_CARDS.show(MAIN_PANEL, DEFAULT_SEARCH_KEY);
            }
        }
    }
    
    /**
     * Helper class for mapping to schemas.
     */
    private class SchemaMapper {
        
        /** Maps Buttons to schemaURIs & InputPanels*/
        private Map itemsToSchemaURI = new HashMap();
        
        private void associateActionWithSchemaURI(String action,
                String schemaURI) {
            Object[] contents = (Object[]) itemsToSchemaURI.get(action);
            if (contents != null)
                ;
            else
                contents = new Object[2];
            contents[0] = schemaURI;
            itemsToSchemaURI.put(action, contents);
        }
        
        /** @return a SchemaURI String.  May return null.
         */
        private String getActionSchemaAssociation(String action) {
            String retString = null;
            Object[] contents =  (Object[]) itemsToSchemaURI.get(action);
            if (contents != null)
                retString = (String) contents[0];
            return retString;
        }
        
        private void associateActionWithInputPanel(String action,
                InputPanel input) {
            Object[] contents =  (Object[]) itemsToSchemaURI.get(action);
            if (contents != null)
                ;
            else
                contents = new Object[2];
            contents[1] = input;
            itemsToSchemaURI.put(action, contents);
        }

        /** @return a SchemaURI String.  May return null.
         */
        private InputPanel getActionInputPanelAssociation(String action) {
            InputPanel retIP = null;
            Object[] contents =  (Object[]) itemsToSchemaURI.get(action);
            if (contents != null)
                retIP = (InputPanel) contents[1];
            return retIP;
        }
    }
}
