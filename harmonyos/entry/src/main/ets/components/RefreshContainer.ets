@Component
export struct RefreshContainer {
  @Link isRefreshing: boolean;
  onRefresh: () => void = () => {};
  @BuilderParam content: () => void;

  build() {
    Refresh({ refreshing: $$this.isRefreshing }) {
      this.content();
    }
    .onRefreshing(() => {
      this.onRefresh();
    })
  }
}