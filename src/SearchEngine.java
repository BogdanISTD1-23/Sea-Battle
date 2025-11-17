import javax.swing.text.JTextComponent;

public class SearchEngine {

  private final JTextComponent textComponent;

  private String lastQuery;
  private boolean caseSensitive;
  private boolean wholeWords;
  private int lastPosition;

  public SearchEngine(JTextComponent textComponent) {
    this.textComponent = textComponent;
  }

  public void updateSearchOptions(String query, boolean caseSensitive, boolean wholeWords) {
    this.lastQuery = query;
    this.caseSensitive = caseSensitive;
    this.wholeWords = wholeWords;
    this.lastPosition = getStartPosition();
  }

  public boolean isQueryValid() {
    return lastQuery != null && !lastQuery.isEmpty();
  }

  public boolean findFirst() {
    if (!isQueryValid()) {
      return false;
    }
    lastPosition = 0;
    return findNextInternal();
  }

  public boolean findNext() {
    if (!isQueryValid()) {
      return false;
    }
    return findNextInternal();
  }

  private boolean findNextInternal() {
    if (!isQueryValid()) {
      return false;
    }
    int start = Math.max(lastPosition, 0);
    int index = findFrom(start);
    if (index < 0 && start > 0) {
      index = findFrom(0);
    }
    if (index >= 0) {
      selectMatch(index, lastQuery.length());
      updateLastPosition(index);
      return true;
    }
    return false;
  }

  public boolean findPrevious() {
    if (!isQueryValid()) {
      return false;
    }
    int caret = getCaretPosition();
    String document = getDocumentSource();
    String query = getProcessedQuery();

    int found = findAllBeforeCaret(document, query, caret);
    if (found >= 0) {
      selectMatch(found, lastQuery.length());
      updateLastPosition(found);
      return true;
    }

    found = findLastInDocument(document, query);
    if (found >= 0) {
      selectMatch(found, lastQuery.length());
      updateLastPosition(found);
      return true;
    }
    return false;
  }

  public void replaceSelection(String replacement) {
    if (replacement == null) {
      replacement = "";
    }
    if (textComponent.getSelectedText() == null) {
      return;
    }
    try {
      int[] bounds = getSelectionBounds();
      performTextReplacement(bounds[0], bounds[1], replacement);
    } catch (Exception e) {
      throw new RuntimeException("Cannot replace text: " + e.getMessage(), e);
    }
  }

  public int replaceAll(String replacement) {
    if (!isQueryValid()) {
      return 0;
    }
    String document = textComponent.getText();
    String processedDoc = getProcessedDocument(document);
    String query = getProcessedQuery();

    StringBuilder result = new StringBuilder(document);
    int count = performReplacement(processedDoc, query, result, replacement);
    if (count > 0) {
      textComponent.setText(result.toString());
    }
    return count;
  }

  private int getStartPosition() {
    if (textComponent.getSelectedText() != null) {
      return textComponent.getSelectionEnd();
    }
    return textComponent.getCaretPosition();
  }

  private int getCaretPosition() {
    int caret = textComponent.getSelectionStart();
    if (caret < 0) {
      caret = textComponent.getCaretPosition();
    }
    return caret;
  }

  private void updateLastPosition(int index) {
    lastPosition = index + lastQuery.length();
  }

  private int findFrom(int start) {
    if (!isQueryValid()) {
      return -1;
    }
    String document = getDocumentSource();
    String query = getProcessedQuery();
    return indexOf(document, query, start);
  }

  private int indexOf(String document, String query, int start) {
    int index = document.indexOf(query, start);
    while (index >= 0) {
      if (!wholeWords || isWholeWord(document, index, query.length())) {
        return index;
      }
      index = document.indexOf(query, index + 1);
    }
    return -1;
  }

    private boolean isWholeWord(String document, int index, int length) {
      if (index > 0 && isWordCharacter(document.charAt(index - 1))) {
        return false;
      }
      if (index + length < document.length() && isWordCharacter(document.charAt(index + length))) {
        return false;
      }
      return true;
    }

    private boolean isWordCharacter(char ch) {
      return Character.isLetterOrDigit(ch) || ch == '_';
    }

    private int findAllBeforeCaret(String document, String query, int caret) {
      int found = -1;
      int pos = 0;

      while (pos < caret && pos < document.length()) {
        pos = indexOf(document, query, pos);
        if (pos == -1 || pos >= caret) {
          break;
        }
        found = pos;
        pos++;
      }
      return found;
    }

    private int findLastInDocument(String document, String query) {
      int found = -1;
      int pos = 0;

      while (pos < document.length()) {
        pos = indexOf(document, query, pos);
        if (pos == -1) {
          break;
        }
        found = pos;
        pos++;
      }
      return found;
    }

    private void selectMatch(int start, int length) {
      textComponent.requestFocus();
      textComponent.setCaretPosition(start);
      textComponent.moveCaretPosition(start + length);
    }

    private int[] getSelectionBounds() {
      return new int[]{textComponent.getSelectionStart(), textComponent.getSelectionEnd()};
    }

    private void performTextReplacement(int start, int end, String replacement) throws Exception {
      textComponent.getDocument().remove(start, end - start);
      textComponent.getDocument().insertString(start, replacement, null);
      textComponent.setCaretPosition(start + replacement.length());
    }

    private int performReplacement(String processedDoc, String query, StringBuilder result, String replacement) {
      int count = 0;
      int offset = 0;

      while (offset < result.length()) {
        int index = indexOf(processedDoc, query, offset);
        if (index < 0) {
          break;
        }
        result.replace(index, index + lastQuery.length(), replacement);
        processedDoc = updateProcessedDocument(result);
        offset = index + replacement.length();
        count++;
      }
      return count;
    }

    private String updateProcessedDocument(StringBuilder result) {
      return caseSensitive ? result.toString() : result.toString().toLowerCase();
    }

    private String getDocumentSource() {
      String text = textComponent.getText();
      return caseSensitive ? text : text.toLowerCase();
    }

    private String getProcessedQuery() {
      if (lastQuery == null) {
        return "";
      }
      return caseSensitive ? lastQuery : lastQuery.toLowerCase();
    }

    private String getProcessedDocument(String document) {
      return caseSensitive ? document : document.toLowerCase();
    }
  }
