(ns aoc.y2022.d01-test
  (:require [aoc.util :as u]
            [aoc.y2022.d01 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2022 1 "example"))

(def input (u/input 2022 1))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
       example-input 24000
       input 66306))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
       example-input 45000
       input 195292))
