(ns aoc.y2020.d22-test
  (:require [aoc.y2020.d22 :refer [part-1 part-2]]
            [aoc.y2020.test-utils :refer [slurp-day]]
            [clojure.test :refer :all]))

(def example "Player 1:
9
2
6
3
1

Player 2:
5
8
4
7
10")

(deftest part-1-test
  (testing "example"
    (is (= 306 (part-1 example))))
  (testing "input"
    (is (= 33473 (part-1 (slurp-day 22))))))

(deftest part-2-test
  (testing "example"
    (is (= 291 (part-2 example))))
  (testing "infinite example"
    (is (= 105 (part-2 "Player 1:\n43\n19\n\nPlayer 2:\n2\n29\n14"))))
  ; slow but correct
  #_(testing "input"
      (is (= 31793 (part-2 (slurp-day 22))))))
