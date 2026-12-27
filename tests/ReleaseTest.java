package cn.local.intern;

class ReleaseTest {
    static void check(boolean value) { if (!value) throw new AssertionError(); }
    public static void main(String[] args) {
        check(Release.newer("v0.10", "0.9"));
        check(Release.newer("v1.0", "0.99"));
        check(Release.newer("v0.6.1", "0.6"));
        check(!Release.newer("v0.6", "0.6"));
        check(!Release.newer("v0.6", "0.6.0"));
        check(!Release.newer("v0.5", "0.6"));
        for (String bad : new String[]{"v0.7-beta", "v0.7/../", "invalid"}) {
            try { Release.newer(bad, "0.6"); throw new AssertionError(); }
            catch (IllegalArgumentException expected) {}
        }
        check(new Release("v0.7", "", "Intern-0.7.apk").link.equals(
            Release.HOME + "/releases/download/v0.7/Intern-0.7.apk"));
        check(new Release("v0.7", "", "").link.equals(Release.HOME + "/releases/tag/v0.7"));
        System.out.println("Release checks PASS: 11");
    }
}
