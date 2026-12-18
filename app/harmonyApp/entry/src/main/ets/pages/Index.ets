import { ArkUIViewController, Compose } from '@cpf-kmp-cmp/compose';
import nativeApi from 'libentry.so';

@Entry
@Component
struct Index {
    private controller: ArkUIViewController = nativeApi.MainArkUIViewController();

    build() {
        Column() {
            Compose({
                controller: this.controller,
                libraryName: 'entry',
                onBackPressed: () => this.controller.onBackPress()
            })
        }
        .width('100%')
        .height('100%')

    }

    onPageHide() {
        this.controller.onPageHide();
    }

    onPageShow() {
        this.controller.onPageShow();
    }

    onBackPressed(): boolean {
        return this.controller.onBackPress();
    }
}
