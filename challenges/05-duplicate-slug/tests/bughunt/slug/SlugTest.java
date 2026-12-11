package bughunt.slug;

import bughunt.TestSupport;

public final class SlugTest {
    private SlugTest() {
    }

    public static void main(String[] args) {
        twoTitlesProduceTheSameSlug();
        punctuationAndSpacesCollapse();
        alreadyLowercaseInputIsStable();
        TestSupport.finish();
    }

    private static void twoTitlesProduceTheSameSlug() {
        TestSupport.equal("hello-world", Slug.slugify("Hello World"), "mixed case becomes lowercase");
        TestSupport.equal("hello-world", Slug.slugify("hello world"), "already lowercase stays stable");
    }

    private static void punctuationAndSpacesCollapse() {
        TestSupport.equal("clean-code", Slug.slugify("  Clean, Code!  "), "punctuation is removed");
    }

    private static void alreadyLowercaseInputIsStable() {
        TestSupport.equal("java-basics", Slug.slugify("Java Basics"), "words are joined with one dash");
    }
}
