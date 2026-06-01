import { answers } from '../../data/answers';

const questionList = [
    "我该主动去联系他/她吗？",
    "现在是离职的好时机吗？",
    "这笔投资/消费值得吗？",
    "这件事我该再坚持一下吗？",
    "他/她是我生命中对的人吗？",
    "我现在的选择是对的吗？",
    "明天去表白会成功吗？",
    "我能熬过目前的难关吗？",
    "这个计划现在执行好吗？",
    "我应该放下过去的执念吗？",
    "生活正在慢慢变好吗？",
    "现在开始学习还来得及吗？",
    "我该拒绝这个请求吗？",
    "这次机会我该全力以赴吗？",
    "今天适合去散散心吗？",
    "我现在应该立刻起床吗？",
    "今晚我要不要早点睡觉？",
    "我可以再赖床 5 分钟吗？",
    "我现在该放下手机去休息吗？",
    "我现在该立刻去写作业/工作吗？",
    "这章内容我需要再复习一遍吗？",
    "今天我要不要去健身房运动？",
    "我现在开始看书能静下心吗？",
    "这顿饭我要不要点个外卖？",
    "今天我要奖励自己一杯奶茶吗？",
    "今天出门 I 需要带伞吗？",
    "周末的聚会我有必要去吗？",
    "我现在就要开始打扫房间吗？",
    "这件衣服今天穿合适吗？",
    "这条信息我该现在就回吗？",
    "那个纠结很久的东西今天要买吗？"
];

Page({
    data: {
        cards: [] as any[],
        selectedCard: -1, // -1 means no card selected
        showResult: false,
        resultTitle: '',
        resultDesc: '',
        isFlipped: false,
        lastVibrateTime: 0,
        windowWidth: 0,
        windowHeight: 0,
        currentQuestion: '',
        isTextFading: false,
        questionTimer: null as any,
        isRevealing: false,
        showFlash: false,
        isDimming: false  // 新增：环境变暗状态
    },

    onLoad() {
        const sysInfo = wx.getSystemInfoSync();

        // Generate 50 cards in a 270° arc
        const cardCount = 50;
        const radius = 260; // rpx
        const arcDegrees = 270; // 270° fan shape
        const startAngle = 135; // Start from bottom-right
        const cards = [];
        const icons = ['✶', '☾', '👁', '☀', '∞'];

        for (let i = 0; i < cardCount; i++) {
            const angleDeg = startAngle + (arcDegrees / (cardCount - 1)) * i;
            const angleRad = (angleDeg * Math.PI) / 180;
            const x = radius * Math.cos(angleRad);
            const y = radius * Math.sin(angleRad);
            const cardRotation = angleDeg + 90;

            cards.push({
                r: cardRotation,
                x: x,
                y: y,
                delay: i * 0.05,
                icon: icons[i % icons.length]
            });
        }

        const initialRandomIndex = Math.floor(Math.random() * questionList.length);
        const initialQuestion = questionList[initialRandomIndex];

        this.setData({
            windowWidth: sysInfo.windowWidth,
            windowHeight: sysInfo.windowHeight,
            cards: cards,
            currentQuestion: `你可以问：“${initialQuestion}”`
        });

        this.startQuestionRotation();
    },

    onUnload() {
        if (this.data.questionTimer) {
            clearInterval(this.data.questionTimer);
        }
    },

    startQuestionRotation() {
        const timer = setInterval(() => {
            this.setData({ isTextFading: true });
            setTimeout(() => {
                const randomIndex = Math.floor(Math.random() * questionList.length);
                const nextQuestion = questionList[randomIndex];
                this.setData({
                    currentQuestion: `你可以问：“${nextQuestion}”`,
                    isTextFading: false
                });
            }, 600);
        }, 8000);
        this.setData({ questionTimer: timer });
    },

    vibrate() {
        const now = Date.now();
        if (now - this.data.lastVibrateTime > 50) {
            wx.vibrateShort({ type: 'light' });
            this.setData({ lastVibrateTime: now });
        }
    },

    // 渐进式心跳震动 - 从慢到快，模拟紧张感递增
    acceleratingHeartbeat() {
        // 震动间隔：4次震动，从350ms加速到150ms（约1秒）
        const intervals = [350, 250, 180, 150];
        let index = 0;

        const nextBeat = () => {
            if (index >= intervals.length) return;

            wx.vibrateShort({ type: 'light' });

            setTimeout(() => {
                index++;
                if (index < intervals.length) {
                    nextBeat();
                }
            }, intervals[index]);
        };

        nextBeat();
    },

    onCardSlideSelect(e: any) {
        const index = e.index;
        if (index === undefined || index === -1 || this.data.showResult || this.data.isRevealing) return;
        this.setData({ selectedCard: index });
        wx.vibrateShort({ type: 'medium' });
    },

    clearSelection() {
        if (this.data.selectedCard !== -1 && !this.data.isRevealing) {
            this.setData({ selectedCard: -1 });
        }
    },

    onCardTap(e: any) {
        const index = e.currentTarget.dataset.index;
        if (this.data.showResult || this.data.isRevealing) return;
        this.setData({ selectedCard: index });
        wx.vibrateShort({ type: 'medium' });
    },

    onReveal() {
        if (this.data.selectedCard === -1 || this.data.isRevealing) return;

        // Phase 1: 立即开始 - 环境变暗 + 开始仪式
        this.setData({
            isRevealing: true,
            isDimming: true  // 触发环境变暗
        });
        wx.vibrateShort({ type: 'medium' });

        // Phase 2: 渐进式心跳震动 (从慢到快，约3秒)
        setTimeout(() => {
            this.acceleratingHeartbeat();
        }, 300);

        // Phase 3: The Flash and Reveal (延长到4.5秒)
        setTimeout(() => {
            this.setData({ showFlash: true });

            // Short delay for the flash to peak
            setTimeout(() => {
                const randomIndex = Math.floor(Math.random() * answers.length);
                const answer = answers[randomIndex];

                this.setData({
                    resultTitle: 'THE ORACLE SPEAKS',
                    resultDesc: answer,
                    showResult: true,
                    isFlipped: false,
                    isRevealing: false,
                    isDimming: false  // 重置环境变暗状态
                });

                // Trigger flip animation shortly after overlay appears
                setTimeout(() => {
                    this.setData({
                        isFlipped: true,
                        showFlash: false
                    });
                    wx.vibrateShort({ type: 'heavy' });
                }, 300);
            }, 400);

        }, 2000); // 仪式时间2秒
    },

    onCloseResult() {
        // 先重置所有状态并清空卡牌
        this.setData({
            showResult: false,
            selectedCard: -1,
            isFlipped: false,
            isRevealing: false,
            isDimming: false,
            cards: []  // 清空卡牌
        });

        // 延迟重新生成卡牌，确保DOM完全更新后再添加新卡牌
        setTimeout(() => {
            const cardCount = 50;
            const radius = 260;
            const arcDegrees = 270;
            const startAngle = 135;
            const cards = [];
            const icons = ['✶', '☾', '👁', '☀', '∞'];

            for (let i = 0; i < cardCount; i++) {
                const angleDeg = startAngle + (arcDegrees / (cardCount - 1)) * i;
                const angleRad = (angleDeg * Math.PI) / 180;
                const x = radius * Math.cos(angleRad);
                const y = radius * Math.sin(angleRad);
                const cardRotation = angleDeg + 90;

                cards.push({
                    r: cardRotation,
                    x: x,
                    y: y,
                    delay: 0,  // 重置时不需要延迟动画
                    icon: icons[i % icons.length]
                });
            }

            this.setData({ cards: cards });
        }, 50);
    },

    onShareAppMessage() {
        return {
            title: '问牌',
            path: '/pages/soul-cards/soul-cards',
            imageUrl: '/assets/images/share.png'
        };
    },

    onShareTimeline() {
        return {
            title: '问牌',
            query: '',
            imageUrl: '/assets/images/share.png'
        };
    }
});
