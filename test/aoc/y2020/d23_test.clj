(ns aoc.y2020.d23-test
  (:require [aoc.y2020.d23 :refer [part-1 part-2]]
            [clojure.test :refer :all]))

(deftest part-1-test
  (testing "example"
    (is (= "92658374" (part-1 [3 8 9 1 2 5 4 6 7] 10)))
    (is (= "67384529" (part-1 [3 8 9 1 2 5 4 6 7] 100))))
  (testing "input"
    (is (= "69852437" (part-1 [9 2 5 1 7 6 8 3 4] 100)))))

(deftest ^:slow part-2-test
  (testing "example"
    (is (= 149245887792 (part-2 [3 8 9 1 2 5 4 6 7]))))
  (testing "input"
    (is (= 91408386135 (part-2 [9 2 5 1 7 6 8 3 4])))))
