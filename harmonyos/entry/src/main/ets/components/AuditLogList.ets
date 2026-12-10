import { AuditLog } from '../models/AuditLog';

/**
 * 审计日志列表组件
 * 操作审计记录（NFR-03.4）
 */
@ComponentV2
export struct AuditLogList {
  @Param logs: AuditLog[] = [];

  build() {
    List({ space: 8 }) {
      ForEach(this.logs, (log: AuditLog) => {
        ListItem() {
          Column() {
            Row() {
              Text(log.操作人)
                .fontSize(14)
                .fontColor($r('app.color.text_primary'))
              Blank()
              Text(log.操作时间)
                .fontSize(12)
                .fontColor($r('app.color.text_secondary'))
            }
            .width('100%')
            Text(log.操作内容)
              .fontSize(12)
              .fontColor($r('app.color.text_secondary'))
              .margin({ top: 4 })
            Text(`IP: ${log.IP}`)
              .fontSize(11)
              .fontColor($r('app.color.text_secondary'))
              .margin({ top: 2 })
          }
          .width('100%')
          .padding(12)
          .backgroundColor($r('app.color.card_background'))
          .borderRadius(8)
        }
      }, (log: AuditLog) => log.记录标识)
    }
    .width('100%')
    .layoutWeight(1)
  }
}