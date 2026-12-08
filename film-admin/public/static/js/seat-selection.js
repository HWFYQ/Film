// ==============================================
// 影院选座购票核心逻辑
// 功能：实现座位选中/取消、选座数量限制、价格计算、按钮状态控制等
// ==============================================

let selectedSeats = []; // 已选座位ID：["3-4", "3-5"]
let singlePrice = 0;    // 单张票价
let maxSeatCount = 6;   // 最大购票数

/**
 * 页面加载完成后的初始化操作
 * 作用：从页面DOM元素中读取配置参数，初始化按钮状态
 */
window.onload = function() {
    // 初始化单张票价：从id为price的元素取值并转为浮点数，兼容空值（空则取0）
    singlePrice = parseFloat(document.getElementById("price").value) || 0;
    // 初始化最大购票数：从id为maxSeatCount的元素取值并转为整数，兼容空值（空则取6）
    maxSeatCount = parseInt(document.getElementById("maxSeatCount").value) || 6;
    // 初始化按钮状态（强制检查）
    updateConfirmBtnStatus();
    console.log("初始化完成：票价=" + singlePrice + "，最大选座数=" + maxSeatCount);
};

/**
 * 座位选中/取消切换的核心逻辑（已优化）
 * @param {HTMLElement} seatDom - 被点击的座位DOM元素
 * @param {number/string} row - 座位所在行号
 * @param {number/string} col - 座位所在列号
 */
function toggleSeat(seatDom, row, col) {
    // 拼接座位唯一标识（格式：行-列，如"3-4"）
    const seatId = `${row}-${col}`;
    console.log("操作座位：" + seatId);

    // 跳过已售座位：如果座位包含"sold"类（已售状态），直接返回不处理
    if (seatDom.classList.contains("sold")) {
        console.log("座位已售，跳过");
        return;
    }

    // 限制最大购票数
    if (!seatDom.classList.contains("selected")) {
        // 已选座位数 >= 最大购票数：提示用户取消部分座位后再选
        if (selectedSeats.length >= maxSeatCount) {
            alert(`最多只能购买${maxSeatCount}张票，请取消部分座位后再试！`);
            return;
        }
        // 为座位DOM添加"selected"类（视觉上标记为选中）
        seatDom.classList.add("selected");
        // 将当前座位ID加入已选数组
        selectedSeats.push(seatId);
        console.log("选中座位，当前已选：" + selectedSeats);
    } else {
        // 取消选中座位
        seatDom.classList.remove("selected");
        // 从已选数组中过滤掉当前座位ID（保留其他座位）
        selectedSeats = selectedSeats.filter(id => id !== seatId);
        console.log("取消座位，当前已选：" + selectedSeats);
    }

    // 强制更新页面状态（确保执行）
    updateSelectedSeatsDisplay();
    updateTotalPrice();
    updateConfirmBtnStatus();
}

/**
 * 更新已选座位的显示文本（格式对齐目标UI）
 * 作用：将["3-4", "3-5"]转为"3排4座 3排5座"的格式展示，并同步到表单隐藏输入框
 */
function updateSelectedSeatsDisplay() {
    const displayDom = document.getElementById("selectedSeatIds");
    const seatsInput = document.getElementById("seatsInput");

    if (selectedSeats.length === 0) {
        displayDom.textContent = "未选择";
        seatsInput.value = "";
    } else {
        const formattedSeats = selectedSeats.map(id => {
            const [row, col] = id.split("-");
            return `${row}排${col}座`;
        });
        displayDom.textContent = formattedSeats.join(" ");
        seatsInput.value = selectedSeats.join(",");
    }
}

/**
 * 更新总价计算与显示
 * 逻辑：总价 = 已选座位数 × 单张票价，结果转为整数（无小数点）
 */
function updateTotalPrice() {
    const total = selectedSeats.length * singlePrice;
    // 获取显示总价的DOM元素和表单隐藏输入框
    const totalDom = document.getElementById("totalPrice");
    const totalInput = document.getElementById("totalPriceInput");
    // 目标图无小数点，改为整数显示
    const formattedTotal = Math.round(total);
    totalDom.textContent = formattedTotal;
    totalInput.value = formattedTotal;
}

/**
 * 按钮状态更新
 * 逻辑：有选中座位则激活按钮，无则禁用
 */
function updateConfirmBtnStatus() {
    const btn = document.getElementById("confirmBtn");
    // 选座数 > 0 立即激活，否则禁用
    if (selectedSeats.length > 0) {
        btn.disabled = false;
        btn.style.backgroundColor = "#ef4238"; // 激活红色
        btn.style.cursor = "pointer";
        console.log("按钮已激活，已选座位数：" + selectedSeats.length);
    } else {
        btn.disabled = true;
        btn.style.backgroundColor = "#ccc"; // 禁用灰色
        btn.style.cursor = "not-allowed";
        console.log("按钮禁用，无选中座位");
    }
}

/**
 * 表单提交校验（保留防错）
 * 作用：防止未选座位、未绑定手机号时提交表单
 */
document.querySelector("form").addEventListener("submit", function(e) {
    if (selectedSeats.length === 0) {
        alert("请选择至少一个座位！");
        e.preventDefault();
        return;
    }
    const phoneDisplay = document.getElementById("phoneDisplay").textContent;
    if (!phoneDisplay || phoneDisplay === "未绑定手机号") {
        alert("请先登录并绑定手机号！");
        e.preventDefault();
        return;
    }
});