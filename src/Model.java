public class Model {
  private View view;

  public Model(View view) {
    this.view = view;
  }

  public void doAction(String command) {
    view.update("Updated");
  }
}
