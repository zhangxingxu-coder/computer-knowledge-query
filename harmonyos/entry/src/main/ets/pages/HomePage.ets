import { RouterUtil, RouteName } from '../router/RouterConfig';

/**
 * 首页
 * 导航入口，展示 6 模块入口卡片（MFR-01.5 查询路径 ≤4 步起点）
 */
@Entry
@Component
export struct HomePage {
  build() {
    Column() {
      // 标题
      Text('计算机知识查询')
        .fontSize(24)
        .fontWeight(FontWeight.Bold)
        .fontColor($r('app.color.text_primary'))
        .width('100%')
        .padding({ left: 16, top: 16, bottom: 16 })

      // 搜索入口
      Row() {
        Text('🔍 搜索知识内容...')
          .fontSize(14)
          .fontColor($r('app.color.text_secondary'))
          .layoutWeight(1)
      }
      .width('100%')
      .height(44)
      .padding({ left: 16, right: 16 })
      .margin({ left: 16, right: 16, bottom: 16 })
      .backgroundColor($r('app.color.app_background'))
      .borderRadius(22)
      .onClick(() => {
        RouterUtil.push(RouteName.SEARCH_RESULT);
      })

      // 6 模块入口卡片
      Grid() {
        GridItem() {
          this.ModuleCard('📚', '领域知识', '浏览计算机领域知识结构')
        }
        .onClick(() => {
          RouterUtil.push(RouteName.DOMAIN_LIST);
        })

        GridItem() {
          this.ModuleCard('🎓', '课程浏览', '按专业浏览课程知识')
        }
        .onClick(() => {
          RouterUtil.push(RouteName.MAJOR_LIST);
        })

        GridItem() {
          this.ModuleCard('📖', '著作阅读', '在线阅读经典著作')
        }
        .onClick(() => {
          RouterUtil.push(RouteName.BOOK_LIST);
        })

        GridItem() {
          this.ModuleCard('🔍', '全文检索', '搜索知识内容与著作')
        }
        .onClick(() => {
          RouterUtil.push(RouteName.SEARCH_RESULT);
        })

        GridItem() {
          this.ModuleCard('⚙️', '内容管理', '录入与维护知识内容')
        }
        .onClick(() => {
          RouterUtil.push(RouteName.CONTENT_ADMIN);
        })

        GridItem() {
          this.ModuleCard('👤', '用户管理', '用户与权限管理')
        }
        .onClick(() => {
          RouterUtil.push(RouteName.USER_MANAGER);
        })
      }
      .columnsTemplate('1fr 1fr')
      .rowsGap(12)
      .columnsGap(12)
      .padding({ left: 16, right: 16 })
      .layoutWeight(1)
    }
    .width('100%')
    .height('100%')
    .backgroundColor($r('app.color.app_background'))
  }

  @Builder
  ModuleCard(icon: string, title: string, desc: string) {
    Column() {
      Text(icon)
        .fontSize(36)
      Text(title)
        .fontSize(16)
        .fontWeight(FontWeight.Medium)
        .fontColor($r('app.color.text_primary'))
        .margin({ top: 8 })
      Text(desc)
        .fontSize(12)
        .fontColor($r('app.color.text_secondary'))
        .margin({ top: 4 })
    }
    .width('100%')
    .height(120)
    .justifyContent(FlexAlign.Center)
    .backgroundColor($r('app.color.card_background'))
    .borderRadius(12)
  }
}