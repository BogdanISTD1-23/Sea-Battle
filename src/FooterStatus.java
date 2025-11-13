public enum FooterStatus {
  SaveFailed("Save failed"), 
  Saved("Saved"), 
  Modified("Modified"), 
  PrintStarted("Print started"), 
  Printed("Printed"),
  PrintFailed("Print failed");

  private String text;

  FooterStatus(String text) {
    this.text = text;
  }

  public String getText() {
    return text;
  } 
}
