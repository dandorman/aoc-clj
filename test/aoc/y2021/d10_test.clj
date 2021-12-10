(ns aoc.y2021.d10-test
  (:require [aoc.y2021.d10 :refer [part-1 part-2]]
            [aocd.core :as data]
            [clojure.test :refer [are deftest]]))

(def example-input
  "[({(<(())[]>[[{[]{<()<>>
[(()[<>])]({[<{<<[]>>(
{([(<{}[<>[]}>{[]{[(<()>
(((({<>}<{<{<>}{[]{[]{}
[[<[([]))<([[{}[[()]]]
[{[{({}]{}}([{[{{{}}([]
{<[[]]>}<{[{[{[]{()[[[]
[<(<(<(<{}))><([]([]()
<{([([[(<>()){}]>(<<{{
<{([{{}}[<[[[<>{}]]]>[]]")

(def input (data/input 2021 10))

(deftest part-1-test
  (are [out in]
    (= out (part-1 in))
    26397 example-input
    316851 input))

(deftest part-2-test
  (are [out in]
    (= out (part-2 in))
    288957 example-input
    2182912364 input))
