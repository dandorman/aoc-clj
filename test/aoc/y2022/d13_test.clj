(ns aoc.y2022.d13-test
  (:require [aoc.util :as u]
            [aoc.y2022.d13 :refer [part-1 part-2]]
            [clojure.test :refer [are deftest]]))

(def example-input (u/input 2022 13 "example"))

(def input (u/input 2022 13))

(deftest part-1-test
  (are [input output] (= output (part-1 input))
                      example-input 13
                      input 5675))

(deftest part-2-test
  (are [input output] (= output (part-2 input))
                      example-input 140
                      input 20383))
