(ns aoc.y2020.d17-test
  (:require [aoc.y2020.d17 :refer [part-1 part-2]]
            [aoc.y2020.test-utils :refer [day-lines]]
            [clojure.test :refer :all]))

(deftest part-1-test
  (testing "example"
    (let [input [".#."
                 "..#"
                 "###"]]
      (is (= 112 (part-1 input)))))
  (testing "input"
    (let [input (day-lines 17)]
      (is (= 291 (part-1 input))))))

(deftest part-2-test
  (testing "example"
    (let [input [".#."
                 "..#"
                 "###"]]
      (is (= 848 (part-2 input)))))
  (testing "input"
    (let [input (day-lines 17)]
      (is (= 1524 (part-2 input))))))
