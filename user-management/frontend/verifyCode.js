// 验证码生成与校验工具
class VerifyCode {
    // 生成4位随机数字验证码
    static generate() {
        let code = '';
        for (let i = 0; i < 4; i++) {
            code += Math.floor(Math.random() * 10);
        }
        // 存储到本地，用于校验
        localStorage.setItem('verifyCode', code);
        return code;
    }

    // 校验验证码
    static check(inputCode) {
        const realCode = localStorage.getItem('verifyCode') || '';
        return inputCode.toLowerCase() === realCode.toLowerCase();
    }
}