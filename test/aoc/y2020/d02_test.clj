(ns aoc.y2020.d02-test
  (:require [aoc.y2020.d02 :refer [part-1 part-2]]
            [aoc.y2020.test-utils :refer [resource-lines]]
            [clojure.java.io :as io]
            [clojure.test :refer [deftest is testing]]))

(deftest part-1-test
  (testing "example input"
    (is (= 2 (part-1 ["1-3 a: abcde"
                      "1-3 b: cdefg"
                      "2-9 c: ccccccccc"]))))
  (testing "input file"
    (is (= 410 (part-1 (resource-lines "day-02.txt"))))))

(deftest part-2-test
  (testing "example input"
    (is (= 1 (part-2 ["1-3 a: abcde"
                      "1-3 b: cdefg"
                      "2-9 c: ccccccccc"]))))
  (testing "input file"
    (is (= 694 (part-2 (resource-lines "day-02.txt"))))))
