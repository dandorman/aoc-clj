(ns aoc.y2021.d07-test
  (:require [aoc.util :as u]
            [aoc.y2021.d07 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2021 7 "example"))

(def input (u/input 2021 7))

(deftest part-1-test
  (are [out in]
    (= out (part-1 in))
    37 example-input
    347449 input))

(deftest part-2-test
  (are [out in]
    (= out (part-2 in))
    168 example-input
    98039527 input))
