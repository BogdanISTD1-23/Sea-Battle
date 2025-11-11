public interface Action {
  ActionCommand getActionCommand();

  void execute();
}
